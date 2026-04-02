package com.churchdevinearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.util.List;

public final class ScheduleDtos {
    private ScheduleDtos() {
    }

    public record ServiceScheduleSongRequest(
            @NotNull Long songId,
            @NotNull Integer positionIndex) {
    }

    public record ServiceScheduleRequest(
            @NotBlank String title,
            String note,
            @NotNull LocalTime serviceTime,
            @NotEmpty List<ServiceScheduleSongRequest> songs) {
    }

    public record ServiceScheduleResponse(
            Long id,
            String title,
            String note,
            LocalTime serviceTime,
            List<CommonDtos.LibrarySongSummary> songs,
            CommonDtos.AuditInfo auditInfo) {
    }
}
