package com.churchdevinearch.dto;

import com.churchdevinearch.entity.NotificationChannel;
import com.churchdevinearch.entity.NotificationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public final class NotificationDtos {
    private NotificationDtos() {
    }

    public record NotificationRequest(
            @NotNull NotificationChannel channel,
            @NotBlank String recipient,
            @NotBlank String message) {
    }

    public record NotificationResponse(
            Long id,
            NotificationChannel channel,
            String recipient,
            String message,
            NotificationStatus status,
            Integer retryCount,
            LocalDateTime nextAttemptAt,
            String lastError,
            String providerMessageId,
            LocalDateTime sentAt,
            CommonDtos.AuditInfo auditInfo) {
    }
}
