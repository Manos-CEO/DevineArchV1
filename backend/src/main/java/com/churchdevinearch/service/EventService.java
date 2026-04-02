package com.churchdevinearch.service;

import com.churchdevinearch.dto.EventDtos;
import com.churchdevinearch.entity.Branch;
import com.churchdevinearch.entity.Church;
import com.churchdevinearch.entity.Event;
import com.churchdevinearch.entity.Member;
import com.churchdevinearch.entity.Tenant;
import com.churchdevinearch.exception.ResourceNotFoundException;
import com.churchdevinearch.repository.BranchRepository;
import com.churchdevinearch.repository.ChurchRepository;
import com.churchdevinearch.repository.EventRepository;
import com.churchdevinearch.repository.MemberRepository;
import com.churchdevinearch.repository.TenantRepository;
import com.churchdevinearch.service.support.AuditService;
import com.churchdevinearch.service.support.CurrentRequestService;
import com.churchdevinearch.service.support.DtoMapper;
import com.churchdevinearch.service.support.HierarchyScopeService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final MemberRepository memberRepository;
    private final ChurchRepository churchRepository;
    private final BranchRepository branchRepository;
    private final TenantRepository tenantRepository;
    private final CurrentRequestService currentRequestService;
    private final DtoMapper dtoMapper;
    private final AuditService auditService;
    private final HierarchyScopeService hierarchyScopeService;

    public EventService(
            EventRepository eventRepository,
            MemberRepository memberRepository,
            ChurchRepository churchRepository,
            BranchRepository branchRepository,
            TenantRepository tenantRepository,
            CurrentRequestService currentRequestService,
            DtoMapper dtoMapper,
            AuditService auditService,
            HierarchyScopeService hierarchyScopeService) {
        this.eventRepository = eventRepository;
        this.memberRepository = memberRepository;
        this.churchRepository = churchRepository;
        this.branchRepository = branchRepository;
        this.tenantRepository = tenantRepository;
        this.currentRequestService = currentRequestService;
        this.dtoMapper = dtoMapper;
        this.auditService = auditService;
        this.hierarchyScopeService = hierarchyScopeService;
    }

    public List<EventDtos.EventResponse> getAllEvents() {
        return hierarchyScopeService.filterEvents(eventRepository.findByTenantId(currentRequestService.currentTenantId())).stream()
                .map(dtoMapper::eventResponse)
                .toList();
    }

    public List<EventDtos.EventResponse> getEventsByDateRange(LocalDateTime start, LocalDateTime end) {
        return hierarchyScopeService.filterEvents(eventRepository.findByTenantIdAndStartTimeBetween(currentRequestService.currentTenantId(), start, end)).stream()
                .map(dtoMapper::eventResponse)
                .toList();
    }

    public EventDtos.EventResponse getEventById(Long id) {
        return dtoMapper.eventResponse(resolveScopedEvent(id));
    }

    public List<EventDtos.EventResponse> getUpcomingEvents(int limit) {
        return hierarchyScopeService.filterEvents(eventRepository.findTop5ByTenantIdOrderByStartTimeAsc(currentRequestService.currentTenantId())).stream()
                .limit(limit)
                .map(dtoMapper::eventResponse)
                .toList();
    }

    public EventDtos.EventResponse createEvent(EventDtos.EventRequest request) {
        Tenant tenant = tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));

        Event event = new Event();
        event.setTenant(tenant);
        applyRequest(event, request);
        Event saved = eventRepository.save(event);
        auditService.record("CREATE", "Event", saved.getId(), "Created event " + saved.getTitle(), null);
        return dtoMapper.eventResponse(saved);
    }

    public EventDtos.EventResponse updateEvent(Long id, EventDtos.EventRequest request) {
        Event event = resolveScopedEvent(id);
        applyRequest(event, request);
        Event saved = eventRepository.save(event);
        auditService.record("UPDATE", "Event", saved.getId(), "Updated event " + saved.getTitle(), null);
        return dtoMapper.eventResponse(saved);
    }

    public void deleteEvent(Long id) {
        Event event = resolveScopedEvent(id);
        eventRepository.delete(event);
        auditService.record("DELETE", "Event", id, "Deleted event " + event.getTitle(), null);
    }

    public Event resolveScopedEvent(Long id) {
        Event event = eventRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found."));
        hierarchyScopeService.ensureAccessibleEvent(event);
        return event;
    }

    private void applyRequest(Event event, EventDtos.EventRequest request) {
        event.setTitle(request.title().trim());
        event.setType(request.type().trim());
        event.setLocation(request.location());
        event.setDescription(request.description());
        event.setStartTime(request.startTime());
        event.setEndTime(request.endTime());

        Church church = request.churchId() == null
                ? null
                : churchRepository.findByIdAndTenantId(request.churchId(), currentRequestService.currentTenantId())
                        .orElseThrow(() -> new ResourceNotFoundException("Church not found."));

        Branch branch = request.branchId() == null
                ? null
                : branchRepository.findByIdAndTenantId(request.branchId(), currentRequestService.currentTenantId())
                        .orElseThrow(() -> new ResourceNotFoundException("Branch not found."));

        HierarchyScopeService.ResolvedHierarchy resolvedHierarchy = hierarchyScopeService.resolveHierarchy(church, branch);
        event.setChurch(resolvedHierarchy.church());
        event.setBranch(resolvedHierarchy.branch());

        Set<Member> volunteers = new HashSet<>();
        if (request.volunteerIds() != null) {
            volunteers = request.volunteerIds().stream()
                    .map(memberId -> memberRepository.findByIdAndTenantId(memberId, currentRequestService.currentTenantId())
                            .orElseThrow(() -> new ResourceNotFoundException("Volunteer member not found: " + memberId)))
                    .peek(member -> hierarchyScopeService.ensureMemberMatchesHierarchy(
                            member,
                            resolvedHierarchy.church(),
                            resolvedHierarchy.branch(),
                            "Volunteer"))
                    .collect(Collectors.toSet());
        }
        event.setVolunteers(volunteers);
    }
}
