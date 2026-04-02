package com.churchdevinearch.repository;

import com.churchdevinearch.entity.Family;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FamilyRepository extends JpaRepository<Family, Long> {
    List<Family> findByTenantId(Long tenantId);

    Optional<Family> findByIdAndTenantId(Long id, Long tenantId);
}
