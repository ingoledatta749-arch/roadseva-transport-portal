
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.roadseva.dto.VehicleDocumentResponse;
import com.roadseva.service.VehicleDocumentService;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleDocumentController {

    private final VehicleDocumentService documentService;

    public VehicleDocumentController(VehicleDocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/{vehicleId}/documents")
    public ResponseEntity<VehicleDocumentResponse> uploadDocument(
            @PathVariable Long vehicleId,
            @RequestParam String documentType,
            @RequestParam MultipartFile file,
            Authentication authentication) {

        VehicleDocumentResponse response = documentService.uploadDocument(
                vehicleId,
                documentType,
                file,
                authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{vehicleId}/documents")
    public ResponseEntity<List<VehicleDocumentResponse>> getMyDocuments(
            @PathVariable Long vehicleId,
            Authentication authentication) {

        return ResponseEntity.ok(
                documentService.getMyDocuments(
                        vehicleId,
                        authentication.getName()
                )
        );
    }
}
