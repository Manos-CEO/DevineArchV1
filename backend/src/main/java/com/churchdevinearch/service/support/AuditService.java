package com.churchdevinearch.service.support;

import com.churchdevinearch.entity.AuditLog;
import com.churchdevinearch.entity.User;
import com.churchdevinearch.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final CurrentRequestService currentRequestService;

    public AuditService(AuditLogRepository auditLogRepository, CurrentRequestService currentRequestService) {
        this.auditLogRepository = auditLogRepository;
        this.currentRequestService = currentRequestService;
    }

    public void record(String action, String entityType, Long entityId, String summary, String metadataJson) {
        AuditLog log = new AuditLog();
        User actor = currentRequestService.currentUser();
        log.setTenant(actor.getTenant());
        log.setActorUser(actor);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setSummary(summary);
        log.setMetadataJson(metadataJson);
        auditLogRepository.save(log);
    }
}
