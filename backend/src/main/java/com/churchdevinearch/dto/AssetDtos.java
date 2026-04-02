package com.churchdevinearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class AssetDtos {
    private AssetDtos() {
    }

    public record AssetRequest(
            @NotBlank String name,
            @NotBlank String category,
            @NotBlank String conditionStatus,
            LocalDate purchaseDate) {
    }

    public record AssetResponse(
            Long id,
            String name,
            String category,
            String conditionStatus,
            LocalDate purchaseDate,
            CommonDtos.AuditInfo auditInfo) {
    }

    public record AssetMaintenanceLogRequest(
            @NotBlank String description,
            @NotNull LocalDate date,
            BigDecimal cost) {
    }

    public record AssetMaintenanceLogResponse(
            Long id,
            Long assetId,
            String description,
            LocalDate date,
            BigDecimal cost,
            CommonDtos.AuditInfo auditInfo) {
    }
}
