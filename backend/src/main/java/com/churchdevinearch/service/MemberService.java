package com.churchdevinearch.service;

import com.churchdevinearch.dto.MemberDtos;
import com.churchdevinearch.entity.Branch;
import com.churchdevinearch.entity.Church;
import com.churchdevinearch.entity.Family;
import com.churchdevinearch.entity.Member;
import com.churchdevinearch.entity.Tenant;
import com.churchdevinearch.exception.ResourceNotFoundException;
import com.churchdevinearch.repository.BranchRepository;
import com.churchdevinearch.repository.ChurchRepository;
import com.churchdevinearch.repository.FamilyRepository;
import com.churchdevinearch.repository.MemberRepository;
import com.churchdevinearch.repository.TenantRepository;
import com.churchdevinearch.service.support.AuditService;
import com.churchdevinearch.service.support.CurrentRequestService;
import com.churchdevinearch.service.support.DtoMapper;
import com.churchdevinearch.service.support.HierarchyScopeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final FamilyRepository familyRepository;
    private final ChurchRepository churchRepository;
    private final BranchRepository branchRepository;
    private final TenantRepository tenantRepository;
    private final CurrentRequestService currentRequestService;
    private final DtoMapper dtoMapper;
    private final AuditService auditService;
    private final HierarchyScopeService hierarchyScopeService;

    public MemberService(
            MemberRepository memberRepository,
            FamilyRepository familyRepository,
            ChurchRepository churchRepository,
            BranchRepository branchRepository,
            TenantRepository tenantRepository,
            CurrentRequestService currentRequestService,
            DtoMapper dtoMapper,
            AuditService auditService,
            HierarchyScopeService hierarchyScopeService) {
        this.memberRepository = memberRepository;
        this.familyRepository = familyRepository;
        this.churchRepository = churchRepository;
        this.branchRepository = branchRepository;
        this.tenantRepository = tenantRepository;
        this.currentRequestService = currentRequestService;
        this.dtoMapper = dtoMapper;
        this.auditService = auditService;
        this.hierarchyScopeService = hierarchyScopeService;
    }

    public List<MemberDtos.MemberResponse> getAllMembers() {
        return hierarchyScopeService.filterMembers(memberRepository.findByTenantId(currentRequestService.currentTenantId())).stream()
                .map(dtoMapper::memberResponse)
                .toList();
    }

    public List<MemberDtos.MemberResponse> searchMembers(String name) {
        return hierarchyScopeService.filterMembers(memberRepository.findByTenantIdAndNameContainingIgnoreCase(currentRequestService.currentTenantId(), name)).stream()
                .map(dtoMapper::memberResponse)
                .toList();
    }

    public MemberDtos.MemberResponse getMemberById(Long id) {
        return dtoMapper.memberResponse(resolveScopedMember(id));
    }

    public MemberDtos.MemberResponse createMember(MemberDtos.MemberRequest request) {
        Tenant tenant = tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));

        Member member = new Member();
        member.setTenant(tenant);
        applyRequest(member, request);
        Member saved = memberRepository.save(member);
        auditService.record("CREATE", "Member", saved.getId(), "Created member " + saved.getName(), null);
        return dtoMapper.memberResponse(saved);
    }

    public MemberDtos.MemberResponse updateMember(Long id, MemberDtos.MemberRequest request) {
        Member member = resolveScopedMember(id);
        applyRequest(member, request);
        Member saved = memberRepository.save(member);
        auditService.record("UPDATE", "Member", saved.getId(), "Updated member " + saved.getName(), null);
        return dtoMapper.memberResponse(saved);
    }

    public void deleteMember(Long id) {
        Member member = resolveScopedMember(id);
        memberRepository.delete(member);
        auditService.record("DELETE", "Member", id, "Deleted member " + member.getName(), null);
    }

    public Member resolveScopedMember(Long id) {
        Member member = memberRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found."));
        hierarchyScopeService.ensureAccessibleMember(member);
        return member;
    }

    private void applyRequest(Member member, MemberDtos.MemberRequest request) {
        member.setName(request.name().trim());
        member.setPhone(request.phone());
        member.setEmail(request.email());
        member.setAge(request.age());
        member.setGender(request.gender());
        member.setOccupation(request.occupation());
        member.setChoirName(request.choirName());
        member.setMemberStatus(request.memberStatus());
        member.setMemberRole(request.memberRole());
        member.setAddress(request.address());

        Family family = request.familyId() == null ? null
                : familyRepository.findByIdAndTenantId(request.familyId(), currentRequestService.currentTenantId())
                        .orElseThrow(() -> new ResourceNotFoundException("Family not found."));
        member.setFamily(family);

        Church church = request.churchId() == null
                ? null
                : churchRepository.findByIdAndTenantId(request.churchId(), currentRequestService.currentTenantId())
                        .orElseThrow(() -> new ResourceNotFoundException("Church not found."));

        Branch branch = request.branchId() == null
                ? null
                : branchRepository.findByIdAndTenantId(request.branchId(), currentRequestService.currentTenantId())
                        .orElseThrow(() -> new ResourceNotFoundException("Branch not found."));

        HierarchyScopeService.ResolvedHierarchy resolvedHierarchy = hierarchyScopeService.resolveHierarchy(church, branch);
        member.setChurch(resolvedHierarchy.church());
        member.setBranch(resolvedHierarchy.branch());
    }
}
