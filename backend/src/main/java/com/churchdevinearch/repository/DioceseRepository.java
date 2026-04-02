package com.churchdevinearch.repository;

import com.churchdevinearch.entity.Diocese;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DioceseRepository extends JpaRepository<Diocese, Long> {
    List<Diocese> findByTenantId(Long tenantId);

    Optional<Diocese> findByTenantIdAndCode(Long tenantId, String code);

    Optional<Diocese> findByIdAndTenantId(Long id, Long tenantId);
}
