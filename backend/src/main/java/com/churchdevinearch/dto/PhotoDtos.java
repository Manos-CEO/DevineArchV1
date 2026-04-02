package com.churchdevinearch.dto;

import jakarta.validation.constraints.NotBlank;

public final class PhotoDtos {
    private PhotoDtos() {
    }

    public record PhotoItemRequest(
            @NotBlank String title,
            String caption,
            @NotBlank String tone,
            @NotBlank String imageUrl) {
    }

    public record PhotoItemResponse(
            Long id,
            String title,
            String caption,
            String tone,
            String imageUrl,
            CommonDtos.AuditInfo auditInfo) {
    }
}
