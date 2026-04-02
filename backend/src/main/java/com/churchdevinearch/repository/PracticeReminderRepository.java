package com.churchdevinearch.repository;

import com.churchdevinearch.entity.PracticeReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PracticeReminderRepository extends JpaRepository<PracticeReminder, Long> {
    List<PracticeReminder> findByTenantIdOrderByCreatedAtDesc(Long tenantId);

    Optional<PracticeReminder> findByIdAndTenantId(Long id, Long tenantId);
}
