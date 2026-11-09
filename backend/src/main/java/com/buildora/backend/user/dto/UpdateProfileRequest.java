package com.buildora.backend.user.dto;
import java.util.List;
import jakarta.validation.constraints.Size;
public record UpdateProfileRequest(
        @Size(max=1000,message="Bio en fazla 1000 karakter olabilir.") String bio,
        List<@Size(max=50,message="Her yetenek en fazla 50 karakter olabilir.") String> skills,
        @Size(max=2048,message="GitHub bağlantısı çok uzun.") String githubUrl,
        @Size(max=2048,message="Portföy bağlantısı çok uzun.") String portfolioUrl,
        @Size(max=160,message="Profesyonel başlık en fazla 160 karakter olabilir.") String professionalTitle,
        @Size(max=120,message="Şehir en fazla 120 karakter olabilir.") String city,
        @Size(max=2048,message="LinkedIn bağlantısı çok uzun.") String linkedinUrl,
        @Size(max=1000,message="İlgilenilen proje alanları en fazla 1000 karakter olabilir.") String projectInterests,
        @Size(max=1000,message="Katkı sunulmak istenen roller en fazla 1000 karakter olabilir.") String contributionRoles,
        @Size(max=120,message="Haftalık süre en fazla 120 karakter olabilir.") String weeklyAvailability) {}
