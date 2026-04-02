package com.churchdevinearch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "notifications.email")
public record NotificationEmailProperties(
        String fromAddress) {

    public boolean configured() {
        return fromAddress != null && !fromAddress.isBlank();
    }
}
