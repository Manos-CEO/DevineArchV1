package com.churchdevinearch.dto;

import java.time.LocalDateTime;

public final class CommonDtos {
    private CommonDtos() {
    }

    public record AuditInfo(LocalDateTime createdAt, LocalDateTime updatedAt) {
    }

    public record TenantSummary(Long id, String name, String subdomain) {
    }

    public record HierarchySummary(Long id, String name, String code) {
    }

    public record FamilySummary(Long id, String name) {
    }

    public record MemberSummary(Long id, String name, String email, String choirName) {
    }

    public record LibrarySongSummary(Long id, String number, String title, String source, String musicalKey) {
    }

    public record MessageResponse(String message) {
    }
}
