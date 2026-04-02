package com.churchdevinearch.repository;

import com.churchdevinearch.entity.ServiceSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceScheduleRepository extends JpaRepository<ServiceSchedule, Long> {
    List<ServiceSchedule> findByTenantIdOrderByServiceTimeAsc(Long tenantId);

    Optional<ServiceSchedule> findByIdAndTenantId(Long id, Long tenantId);
}
