package com.churchdevinearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public final class EventDtos {
    private EventDtos() {
    }

    public record EventRequest(
            @NotBlank String title,
            @NotBlank String type,
            String location,
            String description,
            @NotNull LocalDateTime startTime,
            LocalDateTime endTime,
            Long churchId,
            Long branchId,
            List<Long> volunteerIds) {
    }

    public record EventResponse(
            Long id,
            String title,
            String type,
            String location,
            String description,
            LocalDateTime startTime,
            LocalDateTime endTime,
            CommonDtos.HierarchySummary church,
            CommonDtos.HierarchySummary branch,
            List<CommonDtos.MemberSummary> volunteers,
            CommonDtos.AuditInfo auditInfo) {
    }
}
