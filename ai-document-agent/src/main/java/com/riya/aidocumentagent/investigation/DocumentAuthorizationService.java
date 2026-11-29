package com.riya.aidocumentagent.investigation;

import com.riya.aidocumentagent.document.Document;
import com.riya.aidocumentagent.document.DocumentRepository;
import com.riya.aidocumentagent.security.UserRoleService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class DocumentAuthorizationService {

    private final DocumentRepository documentRepository;
    private final UserRoleService userRoleService;

    public DocumentAuthorizationService(
            DocumentRepository documentRepository,
            UserRoleService userRoleService) {

        this.documentRepository = documentRepository;
        this.userRoleService = userRoleService;
    }

    public List<Long> getAuthorizedDocumentIds(
            String userId,
            List<Long> requestedDocumentIds) {

        List<String> userRoles =
                userRoleService.getRolesForUser(userId);

        if (userRoles.isEmpty()) {
            return List.of();
        }

        Set<String> userRoleSet =
                new HashSet<>(userRoles);

        /*
         * No documentIds means:
         * search across every document the user's role can access.
         */
        if (requestedDocumentIds == null
                || requestedDocumentIds.isEmpty()) {

            List<Document> allDocuments =
                    documentRepository.findAll();

            List<Long> authorizedIds =
                    new ArrayList<>();

            for (Document document : allDocuments) {

                if (hasAccess(document, userRoleSet)) {
                    authorizedIds.add(document.getId());
                }
            }

            return authorizedIds;
        }

        /*
         * documentIds were supplied.
         * They are only a scope restriction.
         * Each document must still pass authorization.
         */
        List<Long> authorizedIds =
                new ArrayList<>();

        for (Long documentId : requestedDocumentIds) {

            Document document =
                    documentRepository.findById(documentId)
                            .orElse(null);

            if (document != null
                    && hasAccess(document, userRoleSet)) {

                authorizedIds.add(documentId);
            }
        }

        return authorizedIds;
    }

    private boolean hasAccess(
            Document document,
            Set<String> userRoles) {

        if (document.getAllowedRoles() == null
                || document.getAllowedRoles().isEmpty()) {

            return false;
        }

        for (String role : document.getAllowedRoles()) {

            if (userRoles.contains(role)) {
                return true;
            }
        }

        return false;
    }
}