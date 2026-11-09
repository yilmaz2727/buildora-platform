package com.buildora.backend.user.service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildora.backend.common.exception.BadRequestException;
import com.buildora.backend.common.exception.NotFoundException;
import com.buildora.backend.common.exception.UnauthorizedException;
import com.buildora.backend.user.dto.ProfileResponse;
import com.buildora.backend.user.dto.UpdateProfileRequest;
import com.buildora.backend.user.dto.UserResponse;
import com.buildora.backend.user.entity.User;
import com.buildora.backend.user.entity.UserProfile;
import com.buildora.backend.user.repository.UserProfileRepository;
import com.buildora.backend.user.repository.UserRepository;
import com.buildora.backend.user.profile.dto.*;
import com.buildora.backend.user.profile.entity.*;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final ProfilePhotoService profilePhotoService;

    public UserService(UserRepository userRepository, UserProfileRepository userProfileRepository,
            ProfilePhotoService profilePhotoService) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.profilePhotoService = profilePhotoService;
    }

    @Transactional(readOnly = true)
    public UserResponse findByAuthenticatedUser(String subject) {
        try {
            Long userId = Long.valueOf(subject);
            return userRepository.findById(userId)
                    .map(UserResponse::from)
                    .orElseThrow(() -> new UnauthorizedException("Kullanıcı bulunamadı."));
        } catch (NumberFormatException exception) {
            throw new UnauthorizedException("Geçersiz kullanıcı kimliği.");
        }
    }

    @Transactional(readOnly = true)
    public ProfileResponse findMyProfile(String subject) {
        User user = findAuthenticatedUser(subject);
        return findProfile(user);
    }

    @Transactional
    public ProfileResponse updateMyProfile(UpdateProfileRequest request, String subject) {
        User user = findAuthenticatedUser(subject);
        List<String> skills = normalizeSkills(request.skills());
        String githubUrl = normalizeUrl(request.githubUrl(), "githubUrl");
        String portfolioUrl = normalizeUrl(request.portfolioUrl(), "portfolioUrl");
        String linkedinUrl = normalizeUrl(request.linkedinUrl(), "linkedinUrl");
        String bio = normalizeOptional(request.bio());

        UserProfile profile = userProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> new UserProfile(user));
        profile.update(bio, skills, githubUrl, portfolioUrl, normalizeOptional(request.professionalTitle()),
                normalizeOptional(request.city()), linkedinUrl, normalizeOptional(request.projectInterests()),
                normalizeOptional(request.contributionRoles()), normalizeOptional(request.weeklyAvailability()));
        return ProfileResponse.from(userProfileRepository.saveAndFlush(profile), profilePhotoService.exists(user.getId()));
    }

    @Transactional
    public Education addEducation(EducationRequest r, String subject) { UserProfile p = ownedProfile(subject); validateDates(r.startDate(), r.endDate(), r.ongoing()); Education e = new Education(p, trim(r.institution()), trim(r.program()), r.startDate(), r.endDate(), r.ongoing()); p.addEducation(e); userProfileRepository.saveAndFlush(p); return p.getEducation().getLast(); }
    @Transactional
    public Education updateEducation(Long id, EducationRequest r, String subject) { Education e = ownedEducation(id, subject); validateDates(r.startDate(), r.endDate(), r.ongoing()); e.update(trim(r.institution()), trim(r.program()), r.startDate(), r.endDate(), r.ongoing()); userProfileRepository.flush(); return e; }
    @Transactional
    public void deleteEducation(Long id, String subject) { UserProfile p=ownedProfile(subject); Education e=p.getEducation().stream().filter(v -> v.getId().equals(id)).findFirst().orElseThrow(() -> new NotFoundException("Eğitim kaydı bulunamadı.")); p.removeEducation(e); userProfileRepository.flush(); }
    @Transactional
    public Experience addExperience(ExperienceRequest r, String subject) { UserProfile p=ownedProfile(subject); validateDates(r.startDate(),r.endDate(),r.ongoing()); Experience e=new Experience(p,trim(r.organization()),trim(r.role()),trim(r.experienceType()),normalizeOptional(r.description()),r.startDate(),r.endDate(),r.ongoing()); p.addExperience(e); userProfileRepository.saveAndFlush(p); return p.getExperiences().getLast(); }
    @Transactional
    public Experience updateExperience(Long id, ExperienceRequest r, String subject) { Experience e=ownedExperience(id,subject); validateDates(r.startDate(),r.endDate(),r.ongoing()); e.update(trim(r.organization()),trim(r.role()),trim(r.experienceType()),normalizeOptional(r.description()),r.startDate(),r.endDate(),r.ongoing()); userProfileRepository.flush(); return e; }
    @Transactional
    public void deleteExperience(Long id,String subject){UserProfile p=ownedProfile(subject); Experience e=p.getExperiences().stream().filter(v->v.getId().equals(id)).findFirst().orElseThrow(()->new NotFoundException("Deneyim kaydı bulunamadı.")); p.removeExperience(e); userProfileRepository.flush();}
    @Transactional
    public ProfileProject addProject(ProjectRequest r,String subject){UserProfile p=ownedProfile(subject); ProfileProject v=new ProfileProject(p,trim(r.name()),trim(r.description()),trim(r.role()),normalizeOptional(r.technologies()),normalizeUrl(r.githubUrl(),"githubUrl"),normalizeUrl(r.demoUrl(),"demoUrl")); p.addProject(v); userProfileRepository.saveAndFlush(p); return p.getProjects().getLast();}
    @Transactional
    public ProfileProject updateProject(Long id,ProjectRequest r,String subject){ProfileProject v=ownedProject(id,subject); v.update(trim(r.name()),trim(r.description()),trim(r.role()),normalizeOptional(r.technologies()),normalizeUrl(r.githubUrl(),"githubUrl"),normalizeUrl(r.demoUrl(),"demoUrl")); userProfileRepository.flush(); return v;}
    @Transactional
    public void deleteProject(Long id,String subject){UserProfile p=ownedProfile(subject); ProfileProject v=p.getProjects().stream().filter(x->x.getId().equals(id)).findFirst().orElseThrow(()->new NotFoundException("Proje bulunamadı.")); p.removeProject(v); userProfileRepository.flush();}
    @Transactional
    public Certification addCertification(CertificationRequest r,String subject){UserProfile p=ownedProfile(subject); validateDates(r.issuedDate(),r.expiresDate(),false); Certification v=new Certification(p,trim(r.name()),trim(r.issuer()),r.issuedDate(),r.expiresDate(),normalizeOptional(r.credentialId()),normalizeUrl(r.verificationUrl(),"verificationUrl")); p.addCertification(v); userProfileRepository.saveAndFlush(p); return p.getCertifications().getLast();}
    @Transactional
    public Certification updateCertification(Long id,CertificationRequest r,String subject){Certification v=ownedCertification(id,subject); validateDates(r.issuedDate(),r.expiresDate(),false); v.update(trim(r.name()),trim(r.issuer()),r.issuedDate(),r.expiresDate(),normalizeOptional(r.credentialId()),normalizeUrl(r.verificationUrl(),"verificationUrl")); userProfileRepository.flush(); return v;}
    @Transactional
    public void deleteCertification(Long id,String subject){UserProfile p=ownedProfile(subject); Certification v=p.getCertifications().stream().filter(x->x.getId().equals(id)).findFirst().orElseThrow(()->new NotFoundException("Sertifika kaydı bulunamadı.")); p.removeCertification(v); userProfileRepository.flush();}

    private UserProfile ownedProfile(String subject) { User user=findAuthenticatedUser(subject); return userProfileRepository.findByUserId(user.getId()).orElseGet(()->userProfileRepository.save(new UserProfile(user))); }
    private Education ownedEducation(Long id,String subject){return ownedProfile(subject).getEducation().stream().filter(e->e.getId().equals(id)).findFirst().orElseThrow(()->new NotFoundException("Eğitim kaydı bulunamadı."));}
    private Experience ownedExperience(Long id,String subject){return ownedProfile(subject).getExperiences().stream().filter(e->e.getId().equals(id)).findFirst().orElseThrow(()->new NotFoundException("Deneyim kaydı bulunamadı."));}
    private ProfileProject ownedProject(Long id,String subject){return ownedProfile(subject).getProjects().stream().filter(e->e.getId().equals(id)).findFirst().orElseThrow(()->new NotFoundException("Proje bulunamadı."));}
    private Certification ownedCertification(Long id,String subject){return ownedProfile(subject).getCertifications().stream().filter(e->e.getId().equals(id)).findFirst().orElseThrow(()->new NotFoundException("Sertifika kaydı bulunamadı."));}
    private void validateDates(LocalDate start,LocalDate end,boolean ongoing){if(end!=null&&end.isBefore(start)) throw new BadRequestException("Bitiş tarihi başlangıç tarihinden önce olamaz."); if(ongoing&&end!=null) throw new BadRequestException("Devam eden kayıtta bitiş tarihi olmamalıdır."); if(!ongoing&&end==null) throw new BadRequestException("Devam etmeyen kayıtta bitiş tarihi gereklidir.");}
    private String trim(String value){return value.trim();}

    @Transactional(readOnly = true)
    public ProfileResponse findProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new com.buildora.backend.common.exception.NotFoundException("Kullanıcı bulunamadı."));
        return findProfile(user);
    }

    private ProfileResponse findProfile(User user) {
        return userProfileRepository.findByUserId(user.getId())
                .map(profile -> ProfileResponse.from(profile, profilePhotoService.exists(user.getId())))
                .orElseGet(() -> ProfileResponse.empty(user, profilePhotoService.exists(user.getId())));
    }

    private User findAuthenticatedUser(String subject) {
        try {
            Long userId = Long.valueOf(subject);
            return userRepository.findById(userId)
                    .orElseThrow(() -> new UnauthorizedException("Kullanıcı bulunamadı."));
        } catch (NumberFormatException exception) {
            throw new UnauthorizedException("Geçersiz kullanıcı kimliği.");
        }
    }

    private List<String> normalizeSkills(List<String> values) {
        List<String> normalized = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        if (values != null) {
            for (String value : values) {
                if (value == null || value.trim().isEmpty()) {
                    continue;
                }
                String skill = value.trim();
                if (seen.add(skill.toLowerCase(Locale.ROOT))) {
                    normalized.add(skill);
                }
            }
        }
        if (normalized.size() > 15) {
            throw new BadRequestException("En fazla 15 yetenek ekleyebilirsiniz.");
        }
        return normalized;
    }

    private String normalizeOptional(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private String normalizeUrl(String value, String field) {
        String normalized = normalizeOptional(value);
        if (normalized == null) {
            return null;
        }
        try {
            URI uri = new URI(normalized);
            String scheme = uri.getScheme();
            if (uri.getHost() == null || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
                throw new BadRequestException(field + " geçerli bir http/https adresi olmalıdır.");
            }
        } catch (URISyntaxException exception) {
            throw new BadRequestException(field + " geçerli bir http/https adresi olmalıdır.");
        }
        return normalized;
    }
}
