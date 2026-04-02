package com.churchdevinearch.repository;

import com.churchdevinearch.entity.ServiceScheduleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceScheduleItemRepository extends JpaRepository<ServiceScheduleItem, Long> {
    List<ServiceScheduleItem> findByScheduleIdAndTenantIdOrderByPositionIndexAsc(Long scheduleId, Long tenantId);

    void deleteByScheduleIdAndTenantId(Long scheduleId, Long tenantId);
}
