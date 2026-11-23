
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.roadseva.dto.DrivingLicenceDocumentResponse;
import com.roadseva.service.DrivingLicenceDocumentService;

@RestController
@RequestMapping("/api/driving-licences")
public class DrivingLicenceDocumentController {

    private final DrivingLicenceDocumentService documentService;

    public DrivingLicenceDocumentController(
            DrivingLicenceDocumentService documentService) {
        this.documentService = documentService;
    }

    // Citizen uploads a document
    @PostMapping("/{applicationId}/documents")
    public ResponseEntity<DrivingLicenceDocumentResponse> uploadDocument(
            @PathVariable Long applicationId,
            @RequestParam String documentType,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {

        return ResponseEntity.ok(
                documentService.uploadDocument(
                        applicationId,
                        documentType,
                        file,
                        authentication.getName()));
    }

    // Citizen views their uploaded documents
    @GetMapping("/{applicationId}/documents")
    public ResponseEntity<List<DrivingLicenceDocumentResponse>>
            getMyDocuments(
                    @PathVariable Long applicationId,
                    Authentication authentication) {

        return ResponseEntity.ok(
                documentService.getMyDocuments(
                        applicationId,
                        authentication.getName()));
    }
}
