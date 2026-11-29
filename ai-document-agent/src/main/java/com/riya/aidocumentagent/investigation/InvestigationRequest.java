package com.riya.aidocumentagent.investigation;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class InvestigationRequest {

    @NotBlank(message = "Question must not be empty")
    private String question;

    private List<Long> documentIds;

    private String userId;

    public InvestigationRequest() {
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public List<Long> getDocumentIds() {
        return documentIds;
    }

    public void setDocumentIds(List<Long> documentIds) {
        this.documentIds = documentIds;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}