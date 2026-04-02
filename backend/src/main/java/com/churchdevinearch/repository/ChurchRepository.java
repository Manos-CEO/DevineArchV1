package com.churchdevinearch.repository;

import com.churchdevinearch.entity.Church;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChurchRepository extends JpaRepository<Church, Long> {
    List<Church> findByTenantId(Long tenantId);

    List<Church> findByTenantIdAndDioceseId(Long tenantId, Long dioceseId);

    Optional<Church> findByTenantIdAndCode(Long tenantId, String code);

    Optional<Church> findByIdAndTenantId(Long id, Long tenantId);
}
