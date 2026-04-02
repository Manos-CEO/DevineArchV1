package com.churchdevinearch.dto;

import com.churchdevinearch.entity.NotificationChannel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class ReminderDtos {
    private ReminderDtos() {
    }

    public record PracticeReminderRequest(
            @NotBlank String title,
            @NotBlank String groupName,
            @NotBlank String scheduleLabel,
            @NotBlank String message,
            @NotNull NotificationChannel channel,
            boolean enabled) {
    }

    public record PracticeReminderResponse(
            Long id,
            String title,
            String groupName,
            String scheduleLabel,
            String message,
            NotificationChannel channel,
            boolean enabled,
            CommonDtos.AuditInfo auditInfo) {
    }
}
