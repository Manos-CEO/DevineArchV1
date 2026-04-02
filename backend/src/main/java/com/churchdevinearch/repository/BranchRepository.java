package com.churchdevinearch.repository;

import com.churchdevinearch.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {
    List<Branch> findByTenantId(Long tenantId);

    List<Branch> findByTenantIdAndChurchId(Long tenantId, Long churchId);

    Optional<Branch> findByTenantIdAndCode(Long tenantId, String code);

    Optional<Branch> findByIdAndTenantId(Long id, Long tenantId);
}
