package com.churchdevinearch.service;

import com.churchdevinearch.dto.FamilyDtos;
import com.churchdevinearch.entity.Family;
import com.churchdevinearch.entity.Tenant;
import com.churchdevinearch.exception.ResourceNotFoundException;
import com.churchdevinearch.repository.FamilyRepository;
import com.churchdevinearch.repository.TenantRepository;
import com.churchdevinearch.service.support.AuditService;
import com.churchdevinearch.service.support.CurrentRequestService;
import com.churchdevinearch.service.support.DtoMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FamilyService {

    private final FamilyRepository familyRepository;
    private final TenantRepository tenantRepository;
    private final CurrentRequestService currentRequestService;
    private final DtoMapper dtoMapper;
    private final AuditService auditService;

    public FamilyService(
            FamilyRepository familyRepository,
            TenantRepository tenantRepository,
            CurrentRequestService currentRequestService,
            DtoMapper dtoMapper,
            AuditService auditService) {
        this.familyRepository = familyRepository;
        this.tenantRepository = tenantRepository;
        this.currentRequestService = currentRequestService;
        this.dtoMapper = dtoMapper;
        this.auditService = auditService;
    }

    public List<FamilyDtos.FamilyResponse> getAllFamilies() {
        return familyRepository.findByTenantId(currentRequestService.currentTenantId()).stream()
                .map(dtoMapper::familyResponse)
                .toList();
    }

    public FamilyDtos.FamilyResponse getFamilyById(Long id) {
        return dtoMapper.familyResponse(resolveFamily(id));
    }

    public FamilyDtos.FamilyResponse createFamily(FamilyDtos.FamilyRequest request) {
        Tenant tenant = tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));

        Family family = new Family();
        family.setTenant(tenant);
        family.setName(request.name().trim());
        Family saved = familyRepository.save(family);
        auditService.record("CREATE", "Family", saved.getId(), "Created family " + saved.getName(), null);
        return dtoMapper.familyResponse(saved);
    }

    public FamilyDtos.FamilyResponse updateFamily(Long id, FamilyDtos.FamilyRequest request) {
        Family family = resolveFamily(id);
        family.setName(request.name().trim());
        Family saved = familyRepository.save(family);
        auditService.record("UPDATE", "Family", saved.getId(), "Updated family " + saved.getName(), null);
        return dtoMapper.familyResponse(saved);
    }

    public void deleteFamily(Long id) {
        Family family = resolveFamily(id);
        familyRepository.delete(family);
        auditService.record("DELETE", "Family", id, "Deleted family " + family.getName(), null);
    }

    public Family resolveFamily(Long id) {
        return familyRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Family not found."));
    }
}
