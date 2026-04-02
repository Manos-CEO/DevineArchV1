package com.churchdevinearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class ExpenseDtos {
    private ExpenseDtos() {
    }

    public record ExpenseRequest(
            @NotBlank String category,
            @NotNull @Positive BigDecimal amount,
            String description,
            String billPath,
            @NotNull LocalDate date) {
    }

    public record ExpenseResponse(
            Long id,
            String category,
            BigDecimal amount,
            String description,
            String billPath,
            LocalDate date,
            CommonDtos.AuditInfo auditInfo) {
    }
}
