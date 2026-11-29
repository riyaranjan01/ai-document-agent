package com.riya.aidocumentagent.investigation;

import jakarta.persistence.*;

@Entity
@Table(name = "evidence")
public class Evidence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "investigation_id", nullable = false)
    private Investigation investigation;

    @Column(nullable = false)
    private Long documentId;

    @Column(nullable = false)
    private Long chunkId;

    @Column(nullable = false)
    private Integer chunkIndex;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    public Evidence() {
    }

    public Evidence(
            Investigation investigation,
            Long documentId,
            Long chunkId,
            Integer chunkIndex,
            String content) {

        this.investigation = investigation;
        this.documentId = documentId;
        this.chunkId = chunkId;
        this.chunkIndex = chunkIndex;
        this.content = content;
    }

    public Long getId() {
        return id;
    }

    public Investigation getInvestigation() {
        return investigation;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public Long getChunkId() {
        return chunkId;
    }

    public Integer getChunkIndex() {
        return chunkIndex;
    }

    public String getContent() {
        return content;
    }
}