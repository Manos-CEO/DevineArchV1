package com.churchdevinearch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.super-admin")
public record SuperAdminProperties(
        boolean enabled,
        String workspace,
        String tenantName,
        String dioceseName,
        String churchName,
        String branchName,
        String username,
        String email,
        String password) {
}
