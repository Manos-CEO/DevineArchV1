package com.churchdevinearch.repository;

import com.churchdevinearch.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long> {
    List<Asset> findByTenantId(Long tenantId);

    Optional<Asset> findByIdAndTenantId(Long id, Long tenantId);
}
