package com.churchdevinearch.dto;

import jakarta.validation.constraints.NotBlank;

public final class FamilyDtos {
    private FamilyDtos() {
    }

    public record FamilyRequest(@NotBlank String name) {
    }

    public record FamilyResponse(Long id, String name, CommonDtos.AuditInfo auditInfo) {
    }
}
