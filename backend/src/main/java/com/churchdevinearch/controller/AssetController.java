package com.churchdevinearch.controller;

import com.churchdevinearch.dto.AssetDtos;
import com.churchdevinearch.service.AssetService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_VOLUNTEER')")
    public List<AssetDtos.AssetResponse> getAllAssets() {
        return assetService.getAllAssets();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_VOLUNTEER')")
    public AssetDtos.AssetResponse getAssetById(@PathVariable Long id) {
        return assetService.getAssetById(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public AssetDtos.AssetResponse createAsset(@Valid @RequestBody AssetDtos.AssetRequest request) {
        return assetService.createAsset(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public AssetDtos.AssetResponse updateAsset(@PathVariable Long id, @Valid @RequestBody AssetDtos.AssetRequest request) {
        return assetService.updateAsset(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN')")
    public void deleteAsset(@PathVariable Long id) {
        assetService.deleteAsset(id);
    }

    @GetMapping("/{assetId}/maintenance")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR','ROLE_VOLUNTEER')")
    public List<AssetDtos.AssetMaintenanceLogResponse> getMaintenanceLogs(@PathVariable Long assetId) {
        return assetService.getMaintenanceLogs(assetId);
    }

    @PostMapping("/{assetId}/maintenance")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public AssetDtos.AssetMaintenanceLogResponse addMaintenanceLog(
            @PathVariable Long assetId,
            @Valid @RequestBody AssetDtos.AssetMaintenanceLogRequest request) {
        return assetService.addMaintenanceLog(assetId, request);
    }
}
