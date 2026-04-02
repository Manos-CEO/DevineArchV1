package com.churchdevinearch.service.notification;

import com.churchdevinearch.config.TwilioProperties;
import com.churchdevinearch.entity.Notification;
import com.churchdevinearch.entity.NotificationChannel;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class TwilioNotificationChannelProvider implements NotificationChannelProvider {

    private final TwilioProperties twilioProperties;

    public TwilioNotificationChannelProvider(TwilioProperties twilioProperties) {
        this.twilioProperties = twilioProperties;
    }

    @PostConstruct
    public void initializeTwilio() {
        if (twilioProperties.configured()) {
            Twilio.init(twilioProperties.accountSid(), twilioProperties.authToken());
        }
    }

    @Override
    public boolean supports(NotificationChannel channel) {
        return channel == NotificationChannel.SMS || channel == NotificationChannel.WHATSAPP;
    }

    @Override
    public NotificationDeliveryResult deliver(Notification notification) {
        if (!twilioProperties.configured()) {
            return NotificationDeliveryResult.failure("Twilio credentials are not configured.");
        }

        try {
            Message message = notification.getChannel() == NotificationChannel.WHATSAPP
                    ? Message.creator(
                            new PhoneNumber("whatsapp:" + notification.getRecipient()),
                            new PhoneNumber("whatsapp:" + twilioProperties.phoneNumber()),
                            notification.getMessage()).create()
                    : Message.creator(
                            new PhoneNumber(notification.getRecipient()),
                            new PhoneNumber(twilioProperties.phoneNumber()),
                            notification.getMessage()).create();
            return NotificationDeliveryResult.success(message.getSid());
        } catch (Exception exception) {
            return NotificationDeliveryResult.failure(exception.getMessage());
        }
    }
}
