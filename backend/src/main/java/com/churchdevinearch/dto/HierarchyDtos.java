package com.churchdevinearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public final class HierarchyDtos {
    private HierarchyDtos() {
    }

    public record DioceseRequest(
            @NotBlank String name,
            @NotBlank String code) {
    }

    public record DioceseResponse(
            Long id,
            String name,
            String code,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
    }

    public record ChurchRequest(
            @NotNull Long dioceseId,
            @NotBlank String name,
            @NotBlank String code,
            boolean motherChurch) {
    }

    public record ChurchResponse(
            Long id,
            String name,
            String code,
            boolean motherChurch,
            CommonDtos.HierarchySummary diocese,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
    }

    public record BranchRequest(
            @NotNull Long churchId,
            @NotBlank String name,
            @NotBlank String code) {
    }

    public record BranchResponse(
            Long id,
            String name,
            String code,
            CommonDtos.HierarchySummary church,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
    }
}
