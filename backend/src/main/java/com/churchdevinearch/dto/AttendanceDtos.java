package com.churchdevinearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public final class AttendanceDtos {
    private AttendanceDtos() {
    }

    public record AttendanceRequest(
            @NotNull Long memberId,
            @NotNull Long eventId,
            @NotNull LocalDate date,
            @NotBlank String status) {
    }

    public record AttendanceResponse(
            Long id,
            LocalDate date,
            String status,
            CommonDtos.MemberSummary member,
            EventDtos.EventResponse event,
            CommonDtos.AuditInfo auditInfo) {
    }
}
