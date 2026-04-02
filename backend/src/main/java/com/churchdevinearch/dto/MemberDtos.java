package com.churchdevinearch.dto;

import com.churchdevinearch.entity.MemberStatus;
import com.churchdevinearch.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public final class MemberDtos {
    private MemberDtos() {
    }

    public record MemberRequest(
            @NotBlank String name,
            String phone,
            @Email String email,
            @PositiveOrZero Integer age,
            String gender,
            String occupation,
            String choirName,
            @NotNull MemberStatus memberStatus,
            @NotNull Role memberRole,
            String address,
            Long familyId,
            Long churchId,
            Long branchId) {
    }

    public record MemberResponse(
            Long id,
            String name,
            String phone,
            String email,
            Integer age,
            String gender,
            String occupation,
            String choirName,
            MemberStatus memberStatus,
            Role memberRole,
            String address,
            CommonDtos.FamilySummary family,
            CommonDtos.HierarchySummary church,
            CommonDtos.HierarchySummary branch,
            CommonDtos.AuditInfo auditInfo) {
    }
}
