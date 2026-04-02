package com.churchdevinearch.service;

import com.churchdevinearch.dto.AssetDtos;
import com.churchdevinearch.entity.Asset;
import com.churchdevinearch.entity.AssetMaintenanceLog;
import com.churchdevinearch.entity.Tenant;
import com.churchdevinearch.exception.ResourceNotFoundException;
import com.churchdevinearch.repository.AssetMaintenanceLogRepository;
import com.churchdevinearch.repository.AssetRepository;
import com.churchdevinearch.repository.TenantRepository;
import com.churchdevinearch.service.support.AuditService;
import com.churchdevinearch.service.support.CurrentRequestService;
import com.churchdevinearch.service.support.DtoMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssetService {

    private final AssetRepository assetRepository;
    private final AssetMaintenanceLogRepository maintenanceLogRepository;
    private final TenantRepository tenantRepository;
    private final CurrentRequestService currentRequestService;
    private final DtoMapper dtoMapper;
    private final AuditService auditService;

    public AssetService(
            AssetRepository assetRepository,
            AssetMaintenanceLogRepository maintenanceLogRepository,
            TenantRepository tenantRepository,
            CurrentRequestService currentRequestService,
            DtoMapper dtoMapper,
            AuditService auditService) {
        this.assetRepository = assetRepository;
        this.maintenanceLogRepository = maintenanceLogRepository;
        this.tenantRepository = tenantRepository;
        this.currentRequestService = currentRequestService;
        this.dtoMapper = dtoMapper;
        this.auditService = auditService;
    }

    public List<AssetDtos.AssetResponse> getAllAssets() {
        return assetRepository.findByTenantId(currentRequestService.currentTenantId()).stream()
                .map(dtoMapper::assetResponse)
                .toList();
    }

    public AssetDtos.AssetResponse getAssetById(Long id) {
        return dtoMapper.assetResponse(resolveAsset(id));
    }

    public AssetDtos.AssetResponse createAsset(AssetDtos.AssetRequest request) {
        Tenant tenant = tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));

        Asset asset = new Asset();
        asset.setTenant(tenant);
        applyRequest(asset, request);
        Asset saved = assetRepository.save(asset);
        auditService.record("CREATE", "Asset", saved.getId(), "Created asset " + saved.getName(), null);
        return dtoMapper.assetResponse(saved);
    }

    public AssetDtos.AssetResponse updateAsset(Long id, AssetDtos.AssetRequest request) {
        Asset asset = resolveAsset(id);
        applyRequest(asset, request);
        Asset saved = assetRepository.save(asset);
        auditService.record("UPDATE", "Asset", saved.getId(), "Updated asset " + saved.getName(), null);
        return dtoMapper.assetResponse(saved);
    }

    public void deleteAsset(Long id) {
        Asset asset = resolveAsset(id);
        assetRepository.delete(asset);
        auditService.record("DELETE", "Asset", id, "Deleted asset " + asset.getName(), null);
    }

    public List<AssetDtos.AssetMaintenanceLogResponse> getMaintenanceLogs(Long assetId) {
        resolveAsset(assetId);
        return maintenanceLogRepository.findByAssetIdAndTenantId(assetId, currentRequestService.currentTenantId()).stream()
                .map(dtoMapper::assetMaintenanceLogResponse)
                .toList();
    }

    public AssetDtos.AssetMaintenanceLogResponse addMaintenanceLog(Long assetId, AssetDtos.AssetMaintenanceLogRequest request) {
        Asset asset = resolveAsset(assetId);

        AssetMaintenanceLog log = new AssetMaintenanceLog();
        log.setTenant(asset.getTenant());
        log.setAsset(asset);
        log.setDescription(request.description().trim());
        log.setDate(request.date());
        log.setCost(request.cost());
        AssetMaintenanceLog saved = maintenanceLogRepository.save(log);
        auditService.record("CREATE", "AssetMaintenanceLog", saved.getId(), "Added maintenance log for asset " + asset.getName(), null);
        return dtoMapper.assetMaintenanceLogResponse(saved);
    }

    private Asset resolveAsset(Long id) {
        return assetRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Asset not found."));
    }

    private void applyRequest(Asset asset, AssetDtos.AssetRequest request) {
        asset.setName(request.name().trim());
        asset.setCategory(request.category().trim());
        asset.setConditionStatus(request.conditionStatus().trim());
        asset.setPurchaseDate(request.purchaseDate());
    }
}
