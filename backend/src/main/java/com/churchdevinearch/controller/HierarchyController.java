package com.churchdevinearch.controller;

import com.churchdevinearch.dto.HierarchyDtos;
import com.churchdevinearch.service.HierarchyService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hierarchy")
public class HierarchyController {

    private final HierarchyService hierarchyService;

    public HierarchyController(HierarchyService hierarchyService) {
        this.hierarchyService = hierarchyService;
    }

    @GetMapping("/dioceses")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public List<HierarchyDtos.DioceseResponse> getDioceses() {
        return hierarchyService.getDioceses();
    }

    @PostMapping("/dioceses")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN')")
    public HierarchyDtos.DioceseResponse createDiocese(@Valid @RequestBody HierarchyDtos.DioceseRequest request) {
        return hierarchyService.createDiocese(request);
    }

    @GetMapping("/churches")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public List<HierarchyDtos.ChurchResponse> getChurches(@RequestParam(required = false) Long dioceseId) {
        return hierarchyService.getChurches(dioceseId);
    }

    @PostMapping("/churches")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN')")
    public HierarchyDtos.ChurchResponse createChurch(@Valid @RequestBody HierarchyDtos.ChurchRequest request) {
        return hierarchyService.createChurch(request);
    }

    @GetMapping("/branches")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN','ROLE_ADMIN','ROLE_PASTOR')")
    public List<HierarchyDtos.BranchResponse> getBranches(@RequestParam(required = false) Long churchId) {
        return hierarchyService.getBranches(churchId);
    }

    @PostMapping("/branches")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN','ROLE_BISHOP','ROLE_DIOCESE_ADMIN','ROLE_CHURCH_ADMIN')")
    public HierarchyDtos.BranchResponse createBranch(@Valid @RequestBody HierarchyDtos.BranchRequest request) {
        return hierarchyService.createBranch(request);
    }
}
