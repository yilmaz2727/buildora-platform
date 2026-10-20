package com.buildora.backend.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UpdateApplicationStatusRequest(
        @NotNull(message = "status zorunludur.")
        @Pattern(regexp = "ACCEPTED|REJECTED", message = "status ACCEPTED veya REJECTED olmalıdır.")
        String status) {
}
