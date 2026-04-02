package com.churchdevinearch.repository;

import com.churchdevinearch.entity.AssetMaintenanceLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssetMaintenanceLogRepository extends JpaRepository<AssetMaintenanceLog, Long> {
    List<AssetMaintenanceLog> findByAssetIdAndTenantId(Long assetId, Long tenantId);

    Optional<AssetMaintenanceLog> findByIdAndTenantId(Long id, Long tenantId);
}
