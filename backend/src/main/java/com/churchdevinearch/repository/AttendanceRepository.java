package com.churchdevinearch.repository;

import com.churchdevinearch.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByTenantIdAndDate(Long tenantId, LocalDate date);

    List<Attendance> findByTenantIdAndEventId(Long tenantId, Long eventId);

    Optional<Attendance> findByIdAndTenantId(Long id, Long tenantId);
}
