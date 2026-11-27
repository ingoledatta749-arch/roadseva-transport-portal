
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.VehicleDocumentResponse;
import com.roadseva.dto.VehicleDocumentReviewRequest;
import com.roadseva.service.VehicleDocumentService;

@RestController
@RequestMapping("/api/admin/vehicle-documents")
public class AdminVehicleDocumentController {

    private final VehicleDocumentService documentService;

    public AdminVehicleDocumentController(
            VehicleDocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    public ResponseEntity<List<VehicleDocumentResponse>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    @PutMapping("/{documentId}/review")
    public ResponseEntity<VehicleDocumentResponse> reviewDocument(
            @PathVariable Long documentId,
            @RequestBody VehicleDocumentReviewRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                documentService.reviewDocument(
                        documentId,
                        request,
                        authentication.getName()
                )
        );
    }
}
