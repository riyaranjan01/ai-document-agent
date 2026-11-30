package com.riya.aidocumentagent.investigation;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import com.riya.aidocumentagent.audit.AuditLog;
import com.riya.aidocumentagent.audit.AuditLogService;
import com.riya.aidocumentagent.audit.AuditLogResponse;

import org.springframework.beans.factory.annotation.Qualifier;

import java.util.ArrayList;
import java.util.List;

@Service
public class InvestigationService {

    private final InvestigationRepository investigationRepository;
    private final EvidenceRepository evidenceRepository;
    private final EvidenceRetrievalService evidenceRetrievalService;
    private final EvidenceSufficiencyService evidenceSufficiencyService;
    private final EvidenceConflictService evidenceConflictService;
    private final InvestigationReasoningService reasoningService;
    private final FallbackInvestigationReasoningService fallbackReasoningService;
    private final AuditLogService auditLogService;
    private final DocumentAuthorizationService documentAuthorizationService;
    private final EvidenceSafetyService evidenceSafetyService;

    public InvestigationService(
            InvestigationRepository investigationRepository,
            EvidenceRepository evidenceRepository,
            EvidenceRetrievalService evidenceRetrievalService,
            EvidenceSufficiencyService evidenceSufficiencyService,
            EvidenceConflictService evidenceConflictService,
            @Qualifier("llmInvestigationReasoningService")
            InvestigationReasoningService reasoningService,
            FallbackInvestigationReasoningService fallbackReasoningService,
            AuditLogService auditLogService,
            DocumentAuthorizationService documentAuthorizationService,
            EvidenceSafetyService evidenceSafetyService) {

        this.investigationRepository = investigationRepository;
        this.evidenceRepository = evidenceRepository;
        this.evidenceRetrievalService = evidenceRetrievalService;
        this.evidenceSufficiencyService = evidenceSufficiencyService;
        this.evidenceConflictService = evidenceConflictService;
        this.reasoningService = reasoningService;
        this.fallbackReasoningService = fallbackReasoningService;
        this.auditLogService = auditLogService;
        this.documentAuthorizationService = documentAuthorizationService;
        this.evidenceSafetyService = evidenceSafetyService;
    }

    public InvestigationResponse investigate(
            InvestigationRequest request) {

        Investigation investigation =
                new Investigation(request.getQuestion());

        investigation.setStatus("IN_PROGRESS");

        Investigation saved =
                investigationRepository.save(investigation);
        
        auditLogService.log(
                saved,
                "INVESTIGATION_STARTED",
                "Investigation started for the submitted question."
        );

        List<Long> authorizedDocumentIds =
                documentAuthorizationService.getAuthorizedDocumentIds(
                        request.getUserId(),
                        request.getDocumentIds()
                );

        List<Document> retrievedEvidence =
                evidenceRetrievalService.retrieveEvidence(
                        request.getQuestion(),
                        authorizedDocumentIds
                );
        
        int retrievedEvidenceCount = retrievedEvidence.size();

        retrievedEvidence =
                evidenceSafetyService.filterSafeEvidence(
                        retrievedEvidence
                );

        int rejectedEvidenceCount =
                retrievedEvidenceCount - retrievedEvidence.size();
        
        auditLogService.log(
                saved,
                "EVIDENCE_RETRIEVED",
                "Retrieved " + retrievedEvidenceCount
                        + " evidence chunk(s) from "
                        + authorizedDocumentIds.size()
                        + " authorized document(s). "
                        + "Rejected " + rejectedEvidenceCount
                        + " unsafe evidence chunk(s)."
        );

        boolean sufficient =
                evidenceSufficiencyService.isSufficient(
                        request.getQuestion(),
                        retrievedEvidence
                );

        boolean conflictDetected =
                evidenceConflictService.hasConflict(
                        retrievedEvidence
                );

        auditLogService.log(
                saved,
                "CONFLICT_CHECKED",
                "Conflict detected: " + conflictDetected
        );

        // No sufficient evidence
        if (!sufficient) {

            investigation.setStatus("COMPLETED");

            investigation.setConclusion(
                    "Insufficient evidence was found to answer the question."
            );

            investigationRepository.save(investigation);

            return new InvestigationResponse(
                    investigation.getId(),
                    investigation.getStatus(),
                    investigation.getConclusion(),
                    List.of(),
                    false,
                    "No relevant evidence was found in the authorized documents.",
                    "Provide additional or more specific documents.",
                    0.0
            );
        }

        // Save retrieved evidence
        List<EvidenceResponse> evidenceResponses =
                new ArrayList<>();

        for (Document document : retrievedEvidence) {

            Long documentId =
                    ((Number) document.getMetadata()
                            .get("documentId"))
                            .longValue();

            Long chunkId =
                    ((Number) document.getMetadata()
                            .get("chunkId"))
                            .longValue();

            Integer chunkIndex =
                    ((Number) document.getMetadata()
                            .get("chunkIndex"))
                            .intValue();

            Evidence evidence = new Evidence(
                    investigation,
                    documentId,
                    chunkId,
                    chunkIndex,
                    document.getText()
            );

            Evidence savedEvidence =
                    evidenceRepository.save(evidence);

            evidenceResponses.add(
                    new EvidenceResponse(
                            savedEvidence.getDocumentId(),
                            savedEvidence.getChunkId(),
                            savedEvidence.getChunkIndex(),
                            savedEvidence.getContent()
                    )
            );
        }

        auditLogService.log(
                saved,
                "EVIDENCE_SAVED",
                "Persisted " + evidenceResponses.size()
                        + " evidence record(s)."
        );

        // Generate conclusion using the configured reasoning service.
        // If AI reasoning fails, use deterministic fallback.
        String conclusion;

        try {

            conclusion =
                    reasoningService.generateConclusion(
                            request.getQuestion(),
                            retrievedEvidence
                    );

        } catch (Exception e) {

            conclusion =
                    fallbackReasoningService.generateFallbackConclusion(
                            request.getQuestion(),
                            retrievedEvidence
                    );
        }

        auditLogService.log(
                saved,
                "REASONING_COMPLETED",
                "Investigation conclusion generated."
        );

        investigation.setStatus("COMPLETED");
        investigation.setConclusion(conclusion);

        investigationRepository.save(investigation);

        auditLogService.log(
                saved,
                "INVESTIGATION_COMPLETED",
                "Investigation completed successfully."
        );
        
        double confidence;

        if (conflictDetected) {
        confidence = 0.5;
        } else if (conclusion.toLowerCase().contains("cannot be answered")
                || conclusion.toLowerCase().contains("insufficient evidence")) {
        confidence = 0.0;
        } else {
        confidence = 0.9;
        }

        return new InvestigationResponse(
                investigation.getId(),
                investigation.getStatus(),
                investigation.getConclusion(),
                evidenceResponses,
                conflictDetected,
                null,
                conflictDetected
                        ? "Review the conflicting evidence before taking action."
                        : "No further action is required.",
                confidence
        );
    }

   public List<AuditLogResponse> getAuditLogs(Long investigationId) {

                return auditLogService.getLogs(investigationId)
                        .stream()
                        .map(log -> new AuditLogResponse(
                                log.getEventType(),
                                log.getMessage(),
                                log.getCreatedAt()
                        ))
                        .toList();
                }
}