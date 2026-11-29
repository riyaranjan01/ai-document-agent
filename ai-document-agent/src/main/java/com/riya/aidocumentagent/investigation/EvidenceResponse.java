package com.riya.aidocumentagent.investigation;

public class EvidenceResponse {

    private Long documentId;
    private Long chunkId;
    private Integer chunkIndex;
    private String content;

    public EvidenceResponse(
            Long documentId,
            Long chunkId,
            Integer chunkIndex,
            String content) {

        this.documentId = documentId;
        this.chunkId = chunkId;
        this.chunkIndex = chunkIndex;
        this.content = content;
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