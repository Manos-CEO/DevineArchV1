package com.churchdevinearch.dto;

import jakarta.validation.constraints.NotBlank;

public final class LibraryDtos {
    private LibraryDtos() {
    }

    public record LibrarySongRequest(
            @NotBlank String number,
            @NotBlank String title,
            @NotBlank String source,
            @NotBlank String musicalKey,
            @NotBlank String tempo,
            @NotBlank String meter,
            String tags,
            @NotBlank String lyrics,
            String audioUrl) {
    }

    public record LibrarySongResponse(
            Long id,
            String number,
            String title,
            String source,
            String musicalKey,
            String tempo,
            String meter,
            String tags,
            String lyrics,
            String audioUrl,
            CommonDtos.AuditInfo auditInfo) {
    }
}
