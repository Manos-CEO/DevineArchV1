package com.churchdevinearch.service;

import com.churchdevinearch.dto.ScheduleDtos;
import com.churchdevinearch.entity.LibrarySong;
import com.churchdevinearch.entity.ServiceSchedule;
import com.churchdevinearch.entity.ServiceScheduleItem;
import com.churchdevinearch.entity.Tenant;
import com.churchdevinearch.exception.ResourceNotFoundException;
import com.churchdevinearch.repository.LibrarySongRepository;
import com.churchdevinearch.repository.ServiceScheduleItemRepository;
import com.churchdevinearch.repository.ServiceScheduleRepository;
import com.churchdevinearch.repository.TenantRepository;
import com.churchdevinearch.service.support.AuditService;
import com.churchdevinearch.service.support.CurrentRequestService;
import com.churchdevinearch.service.support.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScheduleService {

    private final ServiceScheduleRepository serviceScheduleRepository;
    private final ServiceScheduleItemRepository serviceScheduleItemRepository;
    private final LibrarySongRepository librarySongRepository;
    private final TenantRepository tenantRepository;
    private final CurrentRequestService currentRequestService;
    private final DtoMapper dtoMapper;
    private final AuditService auditService;

    public ScheduleService(
            ServiceScheduleRepository serviceScheduleRepository,
            ServiceScheduleItemRepository serviceScheduleItemRepository,
            LibrarySongRepository librarySongRepository,
            TenantRepository tenantRepository,
            CurrentRequestService currentRequestService,
            DtoMapper dtoMapper,
            AuditService auditService) {
        this.serviceScheduleRepository = serviceScheduleRepository;
        this.serviceScheduleItemRepository = serviceScheduleItemRepository;
        this.librarySongRepository = librarySongRepository;
        this.tenantRepository = tenantRepository;
        this.currentRequestService = currentRequestService;
        this.dtoMapper = dtoMapper;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ScheduleDtos.ServiceScheduleResponse> getSchedules() {
        Long tenantId = currentRequestService.currentTenantId();
        return serviceScheduleRepository.findByTenantIdOrderByServiceTimeAsc(tenantId).stream()
                .map(schedule -> {
                    List<LibrarySong> songs = serviceScheduleItemRepository.findByScheduleIdAndTenantIdOrderByPositionIndexAsc(schedule.getId(), tenantId)
                            .stream()
                            .map(ServiceScheduleItem::getSong)
                            .toList();
                    return dtoMapper.scheduleResponse(schedule, songs);
                })
                .toList();
    }

    @Transactional
    public ScheduleDtos.ServiceScheduleResponse createSchedule(ScheduleDtos.ServiceScheduleRequest request) {
        Tenant tenant = tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));

        ServiceSchedule schedule = new ServiceSchedule();
        schedule.setTenant(tenant);
        schedule.setTitle(request.title().trim());
        schedule.setNote(request.note());
        schedule.setServiceTime(request.serviceTime());
        ServiceSchedule saved = serviceScheduleRepository.save(schedule);
        replaceItems(saved, request.songs());
        auditService.record("CREATE", "ServiceSchedule", saved.getId(), "Created service schedule " + saved.getTitle(), null);
        return getScheduleResponse(saved);
    }

    @Transactional
    public ScheduleDtos.ServiceScheduleResponse updateSchedule(Long id, ScheduleDtos.ServiceScheduleRequest request) {
        ServiceSchedule schedule = serviceScheduleRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Service schedule not found."));
        schedule.setTitle(request.title().trim());
        schedule.setNote(request.note());
        schedule.setServiceTime(request.serviceTime());
        ServiceSchedule saved = serviceScheduleRepository.save(schedule);
        replaceItems(saved, request.songs());
        auditService.record("UPDATE", "ServiceSchedule", saved.getId(), "Updated service schedule " + saved.getTitle(), null);
        return getScheduleResponse(saved);
    }

    @Transactional
    public void deleteSchedule(Long id) {
        Long tenantId = currentRequestService.currentTenantId();
        ServiceSchedule schedule = serviceScheduleRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Service schedule not found."));
        serviceScheduleItemRepository.deleteByScheduleIdAndTenantId(id, tenantId);
        serviceScheduleRepository.delete(schedule);
        auditService.record("DELETE", "ServiceSchedule", id, "Deleted service schedule " + schedule.getTitle(), null);
    }

    private void replaceItems(ServiceSchedule schedule, List<ScheduleDtos.ServiceScheduleSongRequest> songRequests) {
        Long tenantId = currentRequestService.currentTenantId();
        serviceScheduleItemRepository.deleteByScheduleIdAndTenantId(schedule.getId(), tenantId);
        for (ScheduleDtos.ServiceScheduleSongRequest songRequest : songRequests) {
            LibrarySong song = librarySongRepository.findByIdAndTenantId(songRequest.songId(), tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Library song not found: " + songRequest.songId()));
            ServiceScheduleItem item = new ServiceScheduleItem();
            item.setTenant(schedule.getTenant());
            item.setSchedule(schedule);
            item.setSong(song);
            item.setPositionIndex(songRequest.positionIndex());
            serviceScheduleItemRepository.save(item);
        }
    }

    private ScheduleDtos.ServiceScheduleResponse getScheduleResponse(ServiceSchedule schedule) {
        List<LibrarySong> songs = serviceScheduleItemRepository.findByScheduleIdAndTenantIdOrderByPositionIndexAsc(
                schedule.getId(),
                currentRequestService.currentTenantId()).stream()
                .map(ServiceScheduleItem::getSong)
                .toList();
        return dtoMapper.scheduleResponse(schedule, songs);
    }
}
