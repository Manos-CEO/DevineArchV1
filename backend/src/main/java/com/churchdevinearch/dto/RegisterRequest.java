package com.churchdevinearch.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    private String tenantName;

    @NotBlank
    private String subdomain;

    @NotBlank
    private String username;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String dioceseName;

    @NotBlank
    private String churchName;

    @NotBlank
    private String branchName;
}
