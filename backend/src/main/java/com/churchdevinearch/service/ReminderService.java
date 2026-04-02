package com.churchdevinearch.service;

import com.churchdevinearch.dto.ReminderDtos;
import com.churchdevinearch.entity.PracticeReminder;
import com.churchdevinearch.entity.Tenant;
import com.churchdevinearch.exception.ResourceNotFoundException;
import com.churchdevinearch.repository.PracticeReminderRepository;
import com.churchdevinearch.repository.TenantRepository;
import com.churchdevinearch.service.support.AuditService;
import com.churchdevinearch.service.support.CurrentRequestService;
import com.churchdevinearch.service.support.DtoMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReminderService {

    private final PracticeReminderRepository practiceReminderRepository;
    private final TenantRepository tenantRepository;
    private final CurrentRequestService currentRequestService;
    private final DtoMapper dtoMapper;
    private final AuditService auditService;

    public ReminderService(
            PracticeReminderRepository practiceReminderRepository,
            TenantRepository tenantRepository,
            CurrentRequestService currentRequestService,
            DtoMapper dtoMapper,
            AuditService auditService) {
        this.practiceReminderRepository = practiceReminderRepository;
        this.tenantRepository = tenantRepository;
        this.currentRequestService = currentRequestService;
        this.dtoMapper = dtoMapper;
        this.auditService = auditService;
    }

    public List<ReminderDtos.PracticeReminderResponse> getReminders() {
        return practiceReminderRepository.findByTenantIdOrderByCreatedAtDesc(currentRequestService.currentTenantId()).stream()
                .map(dtoMapper::practiceReminderResponse)
                .toList();
    }

    public ReminderDtos.PracticeReminderResponse createReminder(ReminderDtos.PracticeReminderRequest request) {
        Tenant tenant = tenantRepository.findById(currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found."));

        PracticeReminder reminder = new PracticeReminder();
        reminder.setTenant(tenant);
        applyRequest(reminder, request);
        PracticeReminder saved = practiceReminderRepository.save(reminder);
        auditService.record("CREATE", "PracticeReminder", saved.getId(), "Created reminder " + saved.getTitle(), null);
        return dtoMapper.practiceReminderResponse(saved);
    }

    public ReminderDtos.PracticeReminderResponse updateReminder(Long id, ReminderDtos.PracticeReminderRequest request) {
        PracticeReminder reminder = practiceReminderRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found."));
        applyRequest(reminder, request);
        PracticeReminder saved = practiceReminderRepository.save(reminder);
        auditService.record("UPDATE", "PracticeReminder", saved.getId(), "Updated reminder " + saved.getTitle(), null);
        return dtoMapper.practiceReminderResponse(saved);
    }

    public void deleteReminder(Long id) {
        PracticeReminder reminder = practiceReminderRepository.findByIdAndTenantId(id, currentRequestService.currentTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Reminder not found."));
        practiceReminderRepository.delete(reminder);
        auditService.record("DELETE", "PracticeReminder", id, "Deleted reminder " + reminder.getTitle(), null);
    }

    private void applyRequest(PracticeReminder reminder, ReminderDtos.PracticeReminderRequest request) {
        reminder.setTitle(request.title().trim());
        reminder.setGroupName(request.groupName().trim());
        reminder.setScheduleLabel(request.scheduleLabel().trim());
        reminder.setMessage(request.message().trim());
        reminder.setChannel(request.channel());
        reminder.setEnabled(request.enabled());
    }
}
