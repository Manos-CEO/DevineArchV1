package com.churchdevinearch.repository;

import com.churchdevinearch.entity.Notification;
import com.churchdevinearch.entity.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByTenantId(Long tenantId);

    List<Notification> findByTenantIdOrderByCreatedAtDesc(Long tenantId);

    List<Notification> findByTenantIdAndStatus(Long tenantId, NotificationStatus status);

    List<Notification> findByStatusInAndNextAttemptAtLessThanEqual(List<NotificationStatus> statuses, LocalDateTime nextAttemptAt);

    Optional<Notification> findByIdAndTenantId(Long id, Long tenantId);
}
