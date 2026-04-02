package com.churchdevinearch.repository;

import com.churchdevinearch.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByTenantId(Long tenantId);

    List<Event> findByTenantIdAndStartTimeBetween(Long tenantId, LocalDateTime start, LocalDateTime end);

    List<Event> findTop5ByTenantIdOrderByStartTimeAsc(Long tenantId);

    Optional<Event> findByIdAndTenantId(Long id, Long tenantId);
}
