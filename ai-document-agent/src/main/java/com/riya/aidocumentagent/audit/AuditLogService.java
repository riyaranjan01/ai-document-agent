package com.riya.aidocumentagent.audit;

import com.riya.aidocumentagent.investigation.Investigation;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(
            Investigation investigation,
            String eventType,
            String message) {

        auditLogRepository.save(
                new AuditLog(
                        investigation,
                        eventType,
                        message
                )
        );
    }

    public List<AuditLog> getLogs(Long investigationId) {
        return auditLogRepository
                .findByInvestigationIdOrderByCreatedAtAsc(
                        investigationId);
    }
}