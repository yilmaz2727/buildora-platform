package com.buildora.backend.project.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildora.backend.common.exception.BadRequestException;
import com.buildora.backend.common.exception.NotFoundException;
import com.buildora.backend.common.exception.UnauthorizedException;
import com.buildora.backend.project.dto.ProjectRequest;
import com.buildora.backend.project.dto.ProjectResponse;
import com.buildora.backend.project.entity.Project;
import com.buildora.backend.project.entity.ProjectStatus;
import com.buildora.backend.project.entity.WorkMode;
import com.buildora.backend.project.repository.ProjectRepository;
import com.buildora.backend.user.entity.User;
import com.buildora.backend.user.repository.UserRepository;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ProjectResponse create(ProjectRequest request, String subject) {
        User owner = userRepository.findById(userId(subject))
                .orElseThrow(() -> new UnauthorizedException("Kullanıcı bulunamadı."));
        Project project = new Project(owner);
        apply(project, request);
        return ProjectResponse.from(projectRepository.saveAndFlush(project));
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> findMine(Pageable pageable, String subject) {
        return projectRepository.findByOwnerIdAndWorkStatus(userId(subject), ProjectStatus.DRAFT, pageable)
                .map(ProjectResponse::from);
    }

    @Transactional(readOnly = true)
    public ProjectResponse findMineById(Long id, String subject) {
        return ProjectResponse.from(ownedDraft(id, userId(subject)));
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request, String subject) {
        Project project = ownedDraft(id, userId(subject));
        apply(project, request);
        return ProjectResponse.from(projectRepository.saveAndFlush(project));
    }

    private Project ownedDraft(Long id, Long ownerId) {
        return projectRepository.findByIdAndOwnerIdAndWorkStatus(id, ownerId, ProjectStatus.DRAFT)
                .orElseThrow(() -> new NotFoundException("Proje taslağı bulunamadı."));
    }

    private void apply(Project project, ProjectRequest request) {
        if (request.startDate() != null && request.estimatedEndDate() != null
                && request.estimatedEndDate().isBefore(request.startDate())) {
            throw new BadRequestException("Tahmini bitiş tarihi başlangıç tarihinden önce olamaz.");
        }
        String city = optional(request.city());
        if (request.workMode() == WorkMode.REMOTE) {
            city = null;
        } else if (city == null) {
            throw new BadRequestException("Ofis ve hibrit çalışma için şehir gereklidir.");
        }
        project.update(request.name().trim(), request.purpose().trim(), request.description().trim(),
                request.maturityStage(), request.workMode(), city, request.startDate(),
                request.estimatedEndDate(), cleanItems(request.technologies(), "Teknolojiler"),
                cleanItems(request.collaborationTools(), "Çalışma araçları"));
    }

    private List<String> cleanItems(List<String> input, String field) {
        if (input == null) return List.of();
        List<String> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String raw : input) {
            String value = optional(raw);
            if (value == null) throw new BadRequestException(field + " boş öğe içeremez.");
            if (value.length() > 80) throw new BadRequestException(field + " öğeleri en fazla 80 karakter olabilir.");
            if (!seen.add(value.toLowerCase(Locale.forLanguageTag("tr-TR")))) {
                throw new BadRequestException(field + " tekrarlanan öğe içeremez.");
            }
            result.add(value);
        }
        return result;
    }

    private String optional(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        return value.trim();
    }

    private Long userId(String subject) {
        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException | NullPointerException exception) {
            throw new UnauthorizedException("Geçersiz kullanıcı kimliği.");
        }
    }
}
