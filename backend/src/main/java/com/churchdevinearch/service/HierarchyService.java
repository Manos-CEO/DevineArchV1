package com.churchdevinearch.service;

import com.churchdevinearch.dto.HierarchyDtos;
import com.churchdevinearch.entity.Branch;
import com.churchdevinearch.entity.Church;
import com.churchdevinearch.entity.Diocese;
import com.churchdevinearch.entity.Tenant;
import com.churchdevinearch.exception.BadRequestException;
import com.churchdevinearch.exception.ResourceNotFoundException;
import com.churchdevinearch.repository.BranchRepository;
import com.churchdevinearch.repository.ChurchRepository;
import com.churchdevinearch.repository.DioceseRepository;
import com.churchdevinearch.repository.TenantRepository;
import com.churchdevinearch.service.support.AuditService;
import com.churchdevinearch.service.support.CurrentRequestService;
import com.churchdevinearch.service.support.DtoMapper;
import com.churchdevinearch.service.support.HierarchyScopeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HierarchyService {

    private final DioceseRepository dioceseRepository;
    private final ChurchRepository churchRepository;
    private final BranchRepository branchRepository;
    private final TenantRepository tenantRepository;
    private final CurrentRequestService currentRequestService;
    private final DtoMapper dtoMapper;
    private final AuditService auditService;
    private final HierarchyScopeService hierarchyScopeService;

    public HierarchyService(
            DioceseRepository dioceseRepository,
            ChurchRepository churchRepository,
            BranchRepository branchRepository,
            TenantRepository tenantRepository,
            CurrentRequestService currentRequestService,
            DtoMapper dtoMapper,
            AuditService auditService,
            HierarchyScopeService hierarchyScopeService) {
        this.dioceseRepository = dioceseRepository;
        this.churchRepository = churchRepository;
        this.branchRepository = branchRepository;
        this.tenantRepository = tenantRepository;
        this.currentRequestService = currentRequestService;
        this.dtoMapper = dtoMapper;
        this.auditService = auditService;
        this.hierarchyScopeService = hierarchyScopeService;
    }

    public List<HierarchyDtos.DioceseResponse> getDioceses() {
        return hierarchyScopeService.filterDioceses(dioceseRepository.findByTenantId(currentRequestService.currentTenantId())).stream()
                .map(dtoMapper::dioceseResponse)
                .toList();
    }

    public HierarchyDtos.DioceseResponse createDiocese(HierarchyDtos.DioceseRequest request) {
        if (dioceseRepository.findByTenantIdAndCode(currentRequestService.currentTenantId(), request.code()).isPresent()) {
            throw new BadRequestException("Diocese code already exists.");
        }

        Tenant tenant = tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));
        Diocese diocese = new Diocese();
        diocese.setTenant(tenant);
        diocese.setName(request.name().trim());
        diocese.setCode(request.code().trim());
        hierarchyScopeService.ensureAccessibleDiocese(diocese);
        Diocese saved = dioceseRepository.save(diocese);
        auditService.record("CREATE", "Diocese", saved.getId(), "Created diocese " + saved.getName(), null);
        return dtoMapper.dioceseResponse(saved);
    }

    public List<HierarchyDtos.ChurchResponse> getChurches(Long dioceseId) {
        if (dioceseId == null) {
            return hierarchyScopeService.filterChurches(churchRepository.findByTenantId(currentRequestService.currentTenantId())).stream()
                    .map(dtoMapper::churchResponse)
                    .toList();
        }

        Diocese diocese = resolveDiocese(dioceseId);
        hierarchyScopeService.ensureAccessibleDiocese(diocese);
        return hierarchyScopeService.filterChurches(churchRepository.findByTenantIdAndDioceseId(currentRequestService.currentTenantId(), dioceseId)).stream()
                .map(dtoMapper::churchResponse)
                .toList();
    }

    public HierarchyDtos.ChurchResponse createChurch(HierarchyDtos.ChurchRequest request) {
        if (churchRepository.findByTenantIdAndCode(currentRequestService.currentTenantId(), request.code()).isPresent()) {
            throw new BadRequestException("Church code already exists.");
        }

        Tenant tenant = tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));
        Diocese diocese = resolveDiocese(request.dioceseId());
        hierarchyScopeService.ensureAccessibleDiocese(diocese);

        Church church = new Church();
        church.setTenant(tenant);
        church.setDiocese(diocese);
        church.setName(request.name().trim());
        church.setCode(request.code().trim());
        church.setMotherChurch(request.motherChurch());
        Church saved = churchRepository.save(church);
        auditService.record("CREATE", "Church", saved.getId(), "Created church " + saved.getName(), null);
        return dtoMapper.churchResponse(saved);
    }

    public List<HierarchyDtos.BranchResponse> getBranches(Long churchId) {
        if (churchId == null) {
            return hierarchyScopeService.filterBranches(branchRepository.findByTenantId(currentRequestService.currentTenantId())).stream()
                    .map(dtoMapper::branchResponse)
                    .toList();
        }

        Church church = resolveChurch(churchId);
        hierarchyScopeService.ensureAccessibleChurch(church);
        return hierarchyScopeService.filterBranches(branchRepository.findByTenantIdAndChurchId(currentRequestService.currentTenantId(), churchId)).stream()
                .map(dtoMapper::branchResponse)
                .toList();
    }

    public HierarchyDtos.BranchResponse createBranch(HierarchyDtos.BranchRequest request) {
        if (branchRepository.findByTenantIdAndCode(currentRequestService.currentTenantId(), request.code()).isPresent()) {
            throw new BadRequestException("Branch code already exists.");
        }

        Tenant tenant = tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));
        Church church = resolveChurch(request.churchId());
        hierarchyScopeService.ensureAccessibleChurch(church);

        Branch branch = new Branch();
        branch.setTenant(tenant);
        branch.setChurch(church);
        branch.setName(request.name().trim());
        branch.setCode(request.code().trim());
        Branch saved = branchRepository.save(branch);
        auditService.record("CREATE", "Branch", saved.getId(), "Created branch " + saved.getName(), null);
        return dtoMapper.branchResponse(saved);
    }

    private Diocese resolveDiocese(Long id) {
        return dioceseRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Diocese not found."));
    }

    private Church resolveChurch(Long id) {
        return churchRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Church not found."));
    }
}
