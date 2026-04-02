package com.churchdevinearch.repository;

import com.churchdevinearch.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByVoucherIdAndTenantIdOrderByIdAsc(Long voucherId, Long tenantId);

    void deleteByVoucherIdAndTenantId(Long voucherId, Long tenantId);
}
