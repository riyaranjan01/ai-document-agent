package com.riya.aidocumentagent.document;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String contentType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column
    private String ownerId;

    @ElementCollection
    @CollectionTable(
            name = "document_roles",
            joinColumns = @JoinColumn(name = "document_id")
    )
    @Column(name = "role")
    private Set<String> allowedRoles = new HashSet<>();

    public Document() {
    }

    public Document(
            String fileName,
            String contentType,
            String content,
            String ownerId) {

        this.fileName = fileName;
        this.contentType = contentType;
        this.content = content;
        this.ownerId = ownerId;
    }

    public Document(
            String fileName,
            String contentType,
            String content) {

        this.fileName = fileName;
        this.contentType = contentType;
        this.content = content;
        this.ownerId = "user1";
    }

    public Long getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public String getContent() {
        return content;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public Set<String> getAllowedRoles() {
        return allowedRoles;
    }

    public void setAllowedRoles(Set<String> allowedRoles) {
        this.allowedRoles = allowedRoles;
    }
}