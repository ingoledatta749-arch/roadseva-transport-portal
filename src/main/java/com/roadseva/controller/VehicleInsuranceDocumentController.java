
package com.roadseva.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.roadseva.dto.VehicleInsuranceResponse;
import com.roadseva.service.VehicleInsuranceService;

@RestController
@RequestMapping("/api/vehicle-insurances")
public class VehicleInsuranceDocumentController {

    private static final String UPLOAD_DIR = "uploads/vehicle-insurance/";

    private final VehicleInsuranceService insuranceService;

    public VehicleInsuranceDocumentController(
            VehicleInsuranceService insuranceService) {
        this.insuranceService = insuranceService;
    }

    @PostMapping(
            value = "/{insuranceId}/upload-document",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VehicleInsuranceResponse> uploadDocument(
            @PathVariable Long insuranceId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file");
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equals("application/pdf")
                || contentType.equals("image/jpeg")
                || contentType.equals("image/png"))) {
            throw new IllegalArgumentException(
                    "Only PDF, JPG and PNG files are allowed");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "File size must not exceed 5 MB");
        }

        Path uploadPath = Paths.get(UPLOAD_DIR).toAbsolutePath();
        Files.createDirectories(uploadPath);

        String originalName = file.getOriginalFilename();
        String extension = "";

        if (originalName != null && originalName.lastIndexOf('.') >= 0) {
            extension = originalName.substring(
                    originalName.lastIndexOf('.'));
        }

        String fileName = UUID.randomUUID() + extension;
        Path filePath = uploadPath.resolve(fileName);

        file.transferTo(filePath.toFile());

        String documentPath = UPLOAD_DIR + fileName;

        VehicleInsuranceResponse response =
                insuranceService.uploadDocument(
                        insuranceId,
                        documentPath,
                        authentication.getName());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
