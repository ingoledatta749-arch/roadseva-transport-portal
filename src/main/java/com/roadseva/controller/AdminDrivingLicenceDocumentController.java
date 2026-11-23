
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.DrivingLicenceDocumentResponse;
import com.roadseva.dto.DrivingLicenceDocumentReviewRequest;
import com.roadseva.service.DrivingLicenceDocumentService;

@RestController
@RequestMapping("/api/admin/driving-licence-documents")
public class AdminDrivingLicenceDocumentController {

    private final DrivingLicenceDocumentService documentService;

    public AdminDrivingLicenceDocumentController(
            DrivingLicenceDocumentService documentService) {
        this.documentService = documentService;
    }

    // Admin views all uploaded documents
    @GetMapping
    public ResponseEntity<List<DrivingLicenceDocumentResponse>>
            getAllDocuments() {

        return ResponseEntity.ok(
                documentService.getAllDocuments());
    }

    // Admin approves or rejects a document
    @PutMapping("/{documentId}/review")
    public ResponseEntity<DrivingLicenceDocumentResponse> reviewDocument(
            @PathVariable Long documentId,
            @RequestBody DrivingLicenceDocumentReviewRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                documentService.reviewDocument(
                        documentId,
                        request.getVerificationStatus(),
                        request.getReviewRemarks(),
                        authentication.getName()));
    }
}
