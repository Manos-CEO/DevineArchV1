package com.churchdevinearch.service;

import com.churchdevinearch.dto.NotificationDtos;
import com.churchdevinearch.entity.Notification;
import com.churchdevinearch.entity.NotificationStatus;
import com.churchdevinearch.entity.Tenant;
import com.churchdevinearch.exception.ResourceNotFoundException;
import com.churchdevinearch.repository.NotificationRepository;
import com.churchdevinearch.repository.TenantRepository;
import com.churchdevinearch.service.support.AuditService;
import com.churchdevinearch.service.support.CurrentRequestService;
import com.churchdevinearch.service.support.DtoMapper;
import com.churchdevinearch.service.notification.NotificationChannelProvider;
import com.churchdevinearch.service.notification.NotificationDeliveryResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final TenantRepository tenantRepository;
    private final CurrentRequestService currentRequestService;
    private final DtoMapper dtoMapper;
    private final AuditService auditService;
    private final List<NotificationChannelProvider> notificationChannelProviders;

    @Value("${notifications.processing-delay-ms:30000}")
    private long processingDelayMs;

    public NotificationService(
            NotificationRepository notificationRepository,
            TenantRepository tenantRepository,
            CurrentRequestService currentRequestService,
            DtoMapper dtoMapper,
            AuditService auditService,
            List<NotificationChannelProvider> notificationChannelProviders) {
        this.notificationRepository = notificationRepository;
        this.tenantRepository = tenantRepository;
        this.currentRequestService = currentRequestService;
        this.dtoMapper = dtoMapper;
        this.auditService = auditService;
        this.notificationChannelProviders = notificationChannelProviders;
    }

    public List<NotificationDtos.NotificationResponse> getAllNotifications() {
        return notificationRepository.findByTenantIdOrderByCreatedAtDesc(currentRequestService.currentTenantId()).stream()
                .map(dtoMapper::notificationResponse)
                .toList();
    }

    public NotificationDtos.NotificationResponse queueNotification(NotificationDtos.NotificationRequest request) {
        Tenant tenant = tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));

        Notification notification = new Notification();
        notification.setTenant(tenant);
        notification.setChannel(request.channel());
        notification.setRecipient(request.recipient().trim());
        notification.setMessage(request.message().trim());
        notification.setStatus(NotificationStatus.QUEUED);
        notification.setRetryCount(0);
        notification.setNextAttemptAt(LocalDateTime.now());
        Notification saved = notificationRepository.save(notification);
        auditService.record("CREATE", "Notification", saved.getId(), "Queued notification to " + saved.getRecipient(), null);
        return dtoMapper.notificationResponse(saved);
    }

    @Scheduled(fixedDelayString = "${notifications.processing-delay-ms:30000}")
    public void processQueuedNotifications() {
        List<NotificationStatus> statuses = List.of(NotificationStatus.QUEUED, NotificationStatus.RETRYING);
        List<Notification> pendingNotifications = notificationRepository.findByStatusInAndNextAttemptAtLessThanEqual(statuses, LocalDateTime.now());
        for (Notification notification : pendingNotifications) {
            processNotification(notification);
        }
    }

    private void processNotification(Notification notification) {
        NotificationChannelProvider provider = notificationChannelProviders.stream()
                .filter(candidate -> candidate.supports(notification.getChannel()))
                .findFirst()
                .orElse(null);

        if (provider == null) {
            failNotification(notification, "No notification provider is registered for channel " + notification.getChannel() + ".");
            return;
        }

        NotificationDeliveryResult result = provider.deliver(notification);
        if (result.success()) {
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
            notification.setProviderMessageId(result.providerMessageId());
            notification.setLastError(null);
            notification.setNextAttemptAt(null);
            notificationRepository.save(notification);
            return;
        }

        failNotification(notification, result.errorMessage());
    }

    private void failNotification(Notification notification, String message) {
        int retries = notification.getRetryCount() + 1;
        notification.setRetryCount(retries);
        notification.setLastError(message);

        if (retries >= 3) {
            notification.setStatus(NotificationStatus.FAILED);
            notification.setNextAttemptAt(null);
        } else {
            notification.setStatus(NotificationStatus.RETRYING);
            notification.setNextAttemptAt(LocalDateTime.now().plusSeconds(Math.max(30, processingDelayMs / 1000)));
        }

        notificationRepository.save(notification);
    }
}
