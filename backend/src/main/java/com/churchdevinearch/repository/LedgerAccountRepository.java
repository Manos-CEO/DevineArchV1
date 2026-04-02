package com.churchdevinearch.repository;

import com.churchdevinearch.entity.LedgerAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LedgerAccountRepository extends JpaRepository<LedgerAccount, Long> {
    List<LedgerAccount> findByTenantIdOrderByAccountTypeAscNameAsc(Long tenantId);

    Optional<LedgerAccount> findByTenantIdAndCode(Long tenantId, String code);

    Optional<LedgerAccount> findByIdAndTenantId(Long id, Long tenantId);
}
