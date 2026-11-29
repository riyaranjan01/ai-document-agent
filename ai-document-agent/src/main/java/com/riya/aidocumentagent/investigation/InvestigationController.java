package com.riya.aidocumentagent.investigation;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.riya.aidocumentagent.audit.AuditLog;
import com.riya.aidocumentagent.audit.AuditLogResponse;
import java.util.List;

@RestController
@RequestMapping("/api/investigations")
public class InvestigationController {

    private final InvestigationService investigationService;

    public InvestigationController(
            InvestigationService investigationService) {
        this.investigationService = investigationService;
    }

    @PostMapping
    public ResponseEntity<InvestigationResponse> investigate(
            @Valid @RequestBody InvestigationRequest request) {

        System.out.println("Question: " + request.getQuestion());
        System.out.println("Document IDs: " + request.getDocumentIds());

        InvestigationResponse response =
                investigationService.investigate(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/audit")
    public ResponseEntity<List<AuditLogResponse>> getAuditLogs(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                investigationService.getAuditLogs(id)
        );
    }
}