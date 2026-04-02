package com.churchdevinearch.repository;

import com.churchdevinearch.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByTenantId(Long tenantId);

    List<Expense> findByTenantIdAndDateBetween(Long tenantId, LocalDate startDate, LocalDate endDate);

    Optional<Expense> findByIdAndTenantId(Long id, Long tenantId);
}
