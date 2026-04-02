package com.churchdevinearch.repository;

import com.churchdevinearch.entity.Donation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {
    List<Donation> findByTenantId(Long tenantId);

    List<Donation> findByTenantIdAndMemberId(Long tenantId, Long memberId);

    List<Donation> findByTenantIdAndDateBetween(Long tenantId, LocalDate startDate, LocalDate endDate);

    Optional<Donation> findByIdAndTenantId(Long id, Long tenantId);
}
