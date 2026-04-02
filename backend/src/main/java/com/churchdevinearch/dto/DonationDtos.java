package com.churchdevinearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class DonationDtos {
    private DonationDtos() {
    }

    public record DonationRequest(
            Long memberId,
            @NotNull @Positive BigDecimal amount,
            @NotBlank String type,
            @NotBlank String paymentMode,
            @NotNull LocalDate date) {
    }

    public record DonationResponse(
            Long id,
            CommonDtos.MemberSummary member,
            BigDecimal amount,
            String type,
            String paymentMode,
            LocalDate date,
            CommonDtos.AuditInfo auditInfo) {
    }
}
