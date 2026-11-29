package com.riya.aidocumentagent.investigation;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "investigations")
public class Investigation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String question;

    @Column(nullable = false)
    private String status;

    @Column(columnDefinition = "TEXT")
    private String conclusion;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Investigation() {
    }

    public Investigation(String question) {
        this.question = question;
        this.status = "STARTED";
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String getStatus() {
        return status;
    }

    public String getConclusion() {
        return conclusion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setConclusion(String conclusion) {
        this.conclusion = conclusion;
    }
}