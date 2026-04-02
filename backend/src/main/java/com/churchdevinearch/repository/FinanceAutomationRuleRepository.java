package com.churchdevinearch.repository;

import com.churchdevinearch.entity.FinanceAutomationRule;
import com.churchdevinearch.entity.FinanceAutomationRuleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinanceAutomationRuleRepository extends JpaRepository<FinanceAutomationRule, Long> {
    List<FinanceAutomationRule> findByTenantIdOrderByRuleNameAsc(Long tenantId);

    List<FinanceAutomationRule> findByTenantIdAndRuleTypeAndActiveTrueOrderByRuleNameAsc(Long tenantId, FinanceAutomationRuleType ruleType);

    List<FinanceAutomationRule> findByRuleTypeAndActiveTrueAndNextRunDateLessThanEqualOrderByIdAsc(FinanceAutomationRuleType ruleType, LocalDate nextRunDate);

    Optional<FinanceAutomationRule> findByIdAndTenantId(Long id, Long tenantId);
}
