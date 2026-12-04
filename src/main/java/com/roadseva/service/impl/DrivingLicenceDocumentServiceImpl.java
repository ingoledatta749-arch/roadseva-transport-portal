
package com.roadseva.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.roadseva.dto.DrivingLicenceDocumentResponse;
import com.roadseva.entity.DrivingLicenceApplication;
import com.roadseva.entity.DrivingLicenceDocument;
import com.roadseva.entity.User;
import com.roadseva.repository.DrivingLicenceDocumentRepository;
import com.roadseva.repository.DrivingLicenceRepository;
import com.roadseva.repository.UserRepository;
import com.roadseva.service.DrivingLicenceDocumentService;

@Service
@Transactional
public class DrivingLicenceDocumentServiceImpl
        implements DrivingLicenceDocumentService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/png"
    );

    private static final Set<String> ALLOWED_DOCUMENT_TYPES = Set.of(
            "IDENTITY_PROOF",
            "ADDRESS_PROOF",
            "AGE_PROOF",
            "PHOTO",
            "PHOTOGRAPH",
            "SIGNATURE",
            "OTHER",
            "MEDICAL_CERTIFICATE"
    );

    private final DrivingLicenceDocumentRepository documentRepository;
    private final DrivingLicenceRepository applicationRepository;
    private final UserRepository userRepository;

    @Value("${roadseva.upload-dir:uploads/driving-licence}")
    private String uploadDirectory;

    public DrivingLicenceDocumentServiceImpl(
            DrivingLicenceDocumentRepository documentRepository,
            DrivingLicenceRepository applicationRepository,
            UserRepository userRepository) {

        this.documentRepository = documentRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    @Override
    public DrivingLicenceDocumentResponse uploadDocument(
            Long applicationId,
            String documentType,
            MultipartFile file,
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() ->
                        new RuntimeException("Citizen not found"));

        DrivingLicenceApplication application =
                applicationRepository.findById(applicationId)
                        .orElseThrow(() ->
                                new RuntimeException("Application not found"));

        if (!application.getCitizen().getUserId()
                .equals(citizen.getUserId())) {
            throw new RuntimeException("Access denied");
        }

        // Validate and normalize document type
        if (documentType == null || documentType.isBlank()) {
            throw new RuntimeException("Document type is required");
        }

        String normalizedDocumentType =
                documentType.trim().toUpperCase();

        if (!ALLOWED_DOCUMENT_TYPES.contains(normalizedDocumentType)) {
            throw new RuntimeException(
                    "Invalid document type: " + normalizedDocumentType);
        }

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select a file");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException(
                    "File size must not exceed 5 MB");
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new RuntimeException(
                    "Only PDF, JPG and PNG files are allowed");
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null ||
                originalFileName.isBlank()) {
            throw new RuntimeException("Invalid file name");
        }

        String extension;

        switch (contentType.toLowerCase()) {
            case "application/pdf":
                extension = ".pdf";
                break;

            case "image/jpeg":
                extension = ".jpg";
                break;

            case "image/png":
                extension = ".png";
                break;

            default:
                throw new RuntimeException("Unsupported file type");
        }

        String storedFileName = UUID.randomUUID() + extension;

        Path uploadPath = Paths.get(uploadDirectory)
                .toAbsolutePath()
                .normalize();

        Path targetPath = uploadPath.resolve(storedFileName)
                .normalize();

        if (!targetPath.startsWith(uploadPath)) {
            throw new RuntimeException("Invalid file path");
        }

        try {
            Files.createDirectories(uploadPath);
            file.transferTo(targetPath);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to upload document", e);
        }

        try {
            DrivingLicenceDocument document =
                    new DrivingLicenceDocument();

            document.setApplication(application);
            document.setDocumentType(normalizedDocumentType);
            document.setOriginalFileName(originalFileName);
            document.setStoredFileName(storedFileName);
            document.setFilePath(targetPath.toString());
            document.setContentType(contentType);
            document.setVerificationStatus("PENDING");

            return mapToResponse(
                    documentRepository.save(document));

        } catch (RuntimeException e) {

            try {
                Files.deleteIfExists(targetPath);
            } catch (IOException ignored) {
                // Preserve the original error.
            }

            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicenceDocumentResponse> getMyDocuments(
            Long applicationId,
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() ->
                        new RuntimeException("Citizen not found"));

        DrivingLicenceApplication application =
                applicationRepository.findById(applicationId)
                        .orElseThrow(() ->
                                new RuntimeException("Application not found"));

        if (!application.getCitizen().getUserId()
                .equals(citizen.getUserId())) {
            throw new RuntimeException("Access denied");
        }

        return documentRepository
                .findByApplicationApplicationIdOrderByUploadedAtDesc(
                        applicationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicenceDocumentResponse> getAllDocuments() {

        return documentRepository.findAllByOrderByUploadedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public DrivingLicenceDocumentResponse reviewDocument(
            Long documentId,
            String verificationStatus,
            String reviewRemarks,
            String adminEmail) {

        if (verificationStatus == null) {
            throw new RuntimeException(
                    "Verification status is required");
        }

        String status = verificationStatus.trim().toUpperCase();

        if (!List.of("APPROVED", "REJECTED").contains(status)) {
            throw new RuntimeException(
                    "Status must be APPROVED or REJECTED");
        }

        if (reviewRemarks == null || reviewRemarks.isBlank()) {
            throw new RuntimeException(
                    "Review remarks are required");
        }

        DrivingLicenceDocument document =
                documentRepository.findById(documentId)
                        .orElseThrow(() ->
                                new RuntimeException("Document not found"));

        document.setVerificationStatus(status);
        document.setReviewRemarks(reviewRemarks);
        document.setReviewedBy(adminEmail);
        document.setReviewedAt(LocalDateTime.now());

        return mapToResponse(documentRepository.save(document));
    }

    private DrivingLicenceDocumentResponse mapToResponse(
            DrivingLicenceDocument document) {

        DrivingLicenceDocumentResponse response =
                new DrivingLicenceDocumentResponse();

        response.setDocumentId(document.getDocumentId());
        response.setApplicationId(
                document.getApplication().getApplicationId());
        response.setDocumentType(document.getDocumentType());
        response.setOriginalFileName(document.getOriginalFileName());
        response.setContentType(document.getContentType());
        response.setUploadedAt(document.getUploadedAt());
        response.setVerificationStatus(
                document.getVerificationStatus());
        response.setReviewedBy(document.getReviewedBy());
        response.setReviewRemarks(document.getReviewRemarks());
        response.setReviewedAt(document.getReviewedAt());

        return response;
    }
}
