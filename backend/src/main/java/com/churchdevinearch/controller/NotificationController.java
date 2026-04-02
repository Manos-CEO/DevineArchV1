package com.churchdevinearch.controller;

import com.churchdevinearch.dto.NotificationDtos;
import com.churchdevinearch.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_VOLUNTEER')")
    public List<NotificationDtos.NotificationResponse> getAllNotifications() {
        return notificationService.getAllNotifications();
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_VOLUNTEER')")
    public NotificationDtos.NotificationResponse queueNotification(@Valid @RequestBody NotificationDtos.NotificationRequest request) {
        return notificationService.queueNotification(request);
    }
}
