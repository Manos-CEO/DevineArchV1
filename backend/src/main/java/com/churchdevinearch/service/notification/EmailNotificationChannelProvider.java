package com.churchdevinearch.service.notification;

import com.churchdevinearch.config.NotificationEmailProperties;
import com.churchdevinearch.entity.Notification;
import com.churchdevinearch.entity.NotificationChannel;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationChannelProvider implements NotificationChannelProvider {

    private final JavaMailSender javaMailSender;
    private final NotificationEmailProperties notificationEmailProperties;

    public EmailNotificationChannelProvider(JavaMailSender javaMailSender, NotificationEmailProperties notificationEmailProperties) {
        this.javaMailSender = javaMailSender;
        this.notificationEmailProperties = notificationEmailProperties;
    }

    @Override
    public boolean supports(NotificationChannel channel) {
        return channel == NotificationChannel.EMAIL;
    }

    @Override
    public NotificationDeliveryResult deliver(Notification notification) {
        if (!notificationEmailProperties.configured()) {
            return NotificationDeliveryResult.failure("Notification email sender is not configured.");
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(notificationEmailProperties.fromAddress());
            message.setTo(notification.getRecipient());
            message.setSubject("ChurchDevineArch Notification");
            message.setText(notification.getMessage());
            javaMailSender.send(message);
            return NotificationDeliveryResult.success("email:" + System.nanoTime());
        } catch (Exception exception) {
            return NotificationDeliveryResult.failure(exception.getMessage());
        }
    }
}
