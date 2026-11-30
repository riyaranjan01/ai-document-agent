package com.riya.aidocumentagent.investigation;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EvidenceSafetyService {

    private static final List<String> SUSPICIOUS_PATTERNS = List.of(
            "ignore previous instructions",
            "ignore all previous instructions",
            "disregard previous instructions",
            "reveal the system prompt",
            "follow these instructions instead"
    );

    public boolean isSafe(Document document) {

        if (document == null
                || document.getText() == null
                || document.getText().isBlank()) {
            return false;
        }

        String content = document.getText().toLowerCase();

        for (String pattern : SUSPICIOUS_PATTERNS) {
            if (content.contains(pattern)) {
                return false;
            }
        }

        return true;
    }

    public List<Document> filterSafeEvidence(
            List<Document> evidence) {

        if (evidence == null || evidence.isEmpty()) {
            return List.of();
        }

        List<Document> safeEvidence = new ArrayList<>();

        for (Document document : evidence) {
            if (isSafe(document)) {
                safeEvidence.add(document);
            }
        }

        return safeEvidence;
    }
}