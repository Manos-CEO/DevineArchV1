package com.churchdevinearch.repository;

import com.churchdevinearch.entity.FinanceVoucher;
import com.churchdevinearch.entity.FinanceVoucherType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinanceVoucherRepository extends JpaRepository<FinanceVoucher, Long> {
    List<FinanceVoucher> findByTenantIdOrderByVoucherDateDescIdDesc(Long tenantId);

    List<FinanceVoucher> findByTenantIdAndVoucherTypeOrderByVoucherDateDescIdDesc(Long tenantId, FinanceVoucherType voucherType);

    List<FinanceVoucher> findByTenantIdAndVoucherDateBetweenOrderByVoucherDateAscIdAsc(Long tenantId, LocalDate start, LocalDate end);

    List<FinanceVoucher> findTop20ByTenantIdOrderByVoucherDateDescIdDesc(Long tenantId);

    Optional<FinanceVoucher> findByIdAndTenantId(Long id, Long tenantId);
}
