package com.riya.aidocumentagent.audit;

import java.time.LocalDateTime;

public class AuditLogResponse {

    private String eventType;
    private String message;
    private LocalDateTime createdAt;

    public AuditLogResponse(
            String eventType,
            String message,
            LocalDateTime createdAt) {

        this.eventType = eventType;
        this.message = message;
        this.createdAt = createdAt;
    }

    public String getEventType() {
        return eventType;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}