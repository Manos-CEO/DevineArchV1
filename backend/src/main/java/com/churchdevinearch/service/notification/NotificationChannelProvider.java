package com.churchdevinearch.service.notification;

import com.churchdevinearch.entity.Notification;
import com.churchdevinearch.entity.NotificationChannel;

public interface NotificationChannelProvider {

    boolean supports(NotificationChannel channel);

    NotificationDeliveryResult deliver(Notification notification);
}
