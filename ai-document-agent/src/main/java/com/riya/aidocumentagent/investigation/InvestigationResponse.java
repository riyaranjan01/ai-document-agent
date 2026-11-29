package com.riya.aidocumentagent.investigation;

import java.util.List;

public class InvestigationResponse {

    private Long investigationId;
    private String status;
    private String conclusion;
    private List<EvidenceResponse> evidence;
    private boolean conflictDetected;
    private String missingInformation;
    private String nextAction;
    private Double confidence;

    public InvestigationResponse(
        Long investigationId,
        String status,
        String conclusion,
        List<EvidenceResponse> evidence,
        boolean conflictDetected,
        String missingInformation,
        String nextAction,
        Double confidence) {

            this.investigationId = investigationId;
            this.status = status;
            this.conclusion = conclusion;
            this.evidence = evidence;
            this.conflictDetected = conflictDetected;
            this.missingInformation = missingInformation;
            this.nextAction = nextAction;
            this.confidence = confidence;
        }

    public Long getInvestigationId() {
        return investigationId;
    }

    public String getStatus() {
        return status;
    }

    public String getConclusion() {
        return conclusion;
    }

    public List<EvidenceResponse> getEvidence() {
        return evidence;
    }

    public boolean isConflictDetected() {
        return conflictDetected;
    }

    public String getMissingInformation() {
        return missingInformation;
    }

    public String getNextAction() {
        return nextAction;
    }

    public Double getConfidence() {
        return confidence;
    }
}