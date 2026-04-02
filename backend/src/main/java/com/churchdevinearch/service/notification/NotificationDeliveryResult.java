package com.churchdevinearch.service.notification;

public record NotificationDeliveryResult(
        boolean success,
        String providerMessageId,
        String errorMessage) {

    public static NotificationDeliveryResult success(String providerMessageId) {
        return new NotificationDeliveryResult(true, providerMessageId, null);
    }

    public static NotificationDeliveryResult failure(String errorMessage) {
        return new NotificationDeliveryResult(false, null, errorMessage);
    }
}
