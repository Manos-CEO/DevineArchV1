package com.churchdevinearch.service;

import com.churchdevinearch.dto.AttendanceDtos;
import com.churchdevinearch.entity.Attendance;
import com.churchdevinearch.entity.Event;
import com.churchdevinearch.entity.Member;
import com.churchdevinearch.entity.Tenant;
import com.churchdevinearch.exception.ResourceNotFoundException;
import com.churchdevinearch.repository.AttendanceRepository;
import com.churchdevinearch.repository.EventRepository;
import com.churchdevinearch.repository.MemberRepository;
import com.churchdevinearch.repository.TenantRepository;
import com.churchdevinearch.service.support.AuditService;
import com.churchdevinearch.service.support.CurrentRequestService;
import com.churchdevinearch.service.support.DtoMapper;
import com.churchdevinearch.service.support.HierarchyScopeService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final MemberRepository memberRepository;
    private final EventRepository eventRepository;
    private final TenantRepository tenantRepository;
    private final CurrentRequestService currentRequestService;
    private final DtoMapper dtoMapper;
    private final AuditService auditService;
    private final HierarchyScopeService hierarchyScopeService;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            MemberRepository memberRepository,
            EventRepository eventRepository,
            TenantRepository tenantRepository,
            CurrentRequestService currentRequestService,
            DtoMapper dtoMapper,
            AuditService auditService,
            HierarchyScopeService hierarchyScopeService) {
        this.attendanceRepository = attendanceRepository;
        this.memberRepository = memberRepository;
        this.eventRepository = eventRepository;
        this.tenantRepository = tenantRepository;
        this.currentRequestService = currentRequestService;
        this.dtoMapper = dtoMapper;
        this.auditService = auditService;
        this.hierarchyScopeService = hierarchyScopeService;
    }

    public List<AttendanceDtos.AttendanceResponse> getAttendanceByDate(LocalDate date) {
        return attendanceRepository.findByTenantIdAndDate(currentRequestService.currentTenantId(), date).stream()
                .filter(attendance -> hierarchyScopeService.canAccessMember(attendance.getMember())
                        && hierarchyScopeService.canAccessEvent(attendance.getEvent()))
                .map(dtoMapper::attendanceResponse)
                .toList();
    }

    public List<AttendanceDtos.AttendanceResponse> getAttendanceByEvent(Long eventId) {
        return attendanceRepository.findByTenantIdAndEventId(currentRequestService.currentTenantId(), eventId).stream()
                .filter(attendance -> hierarchyScopeService.canAccessMember(attendance.getMember())
                        && hierarchyScopeService.canAccessEvent(attendance.getEvent()))
                .map(dtoMapper::attendanceResponse)
                .toList();
    }

    public AttendanceDtos.AttendanceResponse getAttendanceById(Long id) {
        return dtoMapper.attendanceResponse(resolveScopedAttendance(id));
    }

    public AttendanceDtos.AttendanceResponse createAttendance(AttendanceDtos.AttendanceRequest request) {
        Tenant tenant = tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));

        Attendance attendance = new Attendance();
        attendance.setTenant(tenant);
        applyRequest(attendance, request);
        Attendance saved = attendanceRepository.save(attendance);
        auditService.record("CREATE", "Attendance", saved.getId(), "Created attendance record", null);
        return dtoMapper.attendanceResponse(saved);
    }

    public AttendanceDtos.AttendanceResponse updateAttendance(Long id, AttendanceDtos.AttendanceRequest request) {
        Attendance attendance = resolveScopedAttendance(id);
        applyRequest(attendance, request);
        Attendance saved = attendanceRepository.save(attendance);
        auditService.record("UPDATE", "Attendance", saved.getId(), "Updated attendance record", null);
        return dtoMapper.attendanceResponse(saved);
    }

    public void deleteAttendance(Long id) {
        Attendance attendance = resolveScopedAttendance(id);
        attendanceRepository.delete(attendance);
        auditService.record("DELETE", "Attendance", id, "Deleted attendance record", null);
    }

    private Attendance resolveScopedAttendance(Long id) {
        Attendance attendance = attendanceRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found."));
        hierarchyScopeService.ensureAccessibleMember(attendance.getMember());
        hierarchyScopeService.ensureAccessibleEvent(attendance.getEvent());
        return attendance;
    }

    private void applyRequest(Attendance attendance, AttendanceDtos.AttendanceRequest request) {
        Member member = memberRepository.findByIdAndTenantId(request.memberId(), currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found."));
        Event event = eventRepository.findByIdAndTenantId(request.eventId(), currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found."));
        hierarchyScopeService.ensureAccessibleMember(member);
        hierarchyScopeService.ensureAccessibleEvent(event);
        hierarchyScopeService.ensureMemberMatchesHierarchy(member, event.getChurch(), event.getBranch(), "Attendance member");
        attendance.setMember(member);
        attendance.setEvent(event);
        attendance.setDate(request.date());
        attendance.setStatus(request.status().trim());
    }
}
