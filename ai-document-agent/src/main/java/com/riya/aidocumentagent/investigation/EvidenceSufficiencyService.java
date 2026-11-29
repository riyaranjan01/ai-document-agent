package com.riya.aidocumentagent.investigation;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EvidenceSufficiencyService {

    public boolean isSufficient(
            String question,
            List<Document> evidence) {

        if (question == null || question.trim().isEmpty()) {
            return false;
        }

        if (evidence == null || evidence.isEmpty()) {
            return false;
        }

        return true;
    }
}