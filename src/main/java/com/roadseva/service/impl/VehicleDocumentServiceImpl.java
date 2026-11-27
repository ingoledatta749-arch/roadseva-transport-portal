package com.roadseva.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.roadseva.dto.VehicleDocumentResponse;
import com.roadseva.dto.VehicleDocumentReviewRequest;
import com.roadseva.entity.User;
import com.roadseva.entity.VehicleDocument;
import com.roadseva.entity.VehicleRegistration;
import com.roadseva.repository.UserRepository;
import com.roadseva.repository.VehicleDocumentRepository;
import com.roadseva.repository.VehicleRegistrationRepository;
import com.roadseva.service.VehicleDocumentService;

@Service
@Transactional
public class VehicleDocumentServiceImpl implements VehicleDocumentService {

    private final VehicleDocumentRepository documentRepository;
    private final VehicleRegistrationRepository vehicleRepository;
    private final UserRepository userRepository;

    @Value("${roadseva.upload-dir:uploads}")
    private String uploadDirectory;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "RC_PROOF",
            "INSURANCE",
            "POLLUTION_CERTIFICATE",
            "VEHICLE_PHOTOGRAPH",
            "IDENTITY_PROOF"
    );

    public VehicleDocumentServiceImpl(
            VehicleDocumentRepository documentRepository,
            VehicleRegistrationRepository vehicleRepository,
            UserRepository userRepository) {
        this.documentRepository = documentRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    @Override
    public VehicleDocumentResponse uploadDocument(
            Long vehicleId,
            String documentType,
            MultipartFile file,
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new RuntimeException("Citizen not found"));

        VehicleRegistration vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        if (!vehicle.getCitizen().getUserId().equals(citizen.getUserId())) {
            throw new RuntimeException("Access denied");
        }

        if (documentType == null ||
                !ALLOWED_TYPES.contains(documentType.toUpperCase())) {
            throw new RuntimeException("Invalid document type");
        }

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select a file");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new RuntimeException("File size must not exceed 5 MB");
        }

        String contentType = file.getContentType();

        if (contentType == null || !Set.of(
                "application/pdf",
                "image/jpeg",
                "image/png"
        ).contains(contentType)) {
            throw new RuntimeException("Only PDF, JPG and PNG files are allowed");
        }

        String originalName = Path.of(file.getOriginalFilename() == null
                ? "document"
                : file.getOriginalFilename()).getFileName().toString();

        String storedName = UUID.randomUUID() + "_" + originalName;
        Path directory = Paths.get(uploadDirectory, "vehicle-documents")
                .toAbsolutePath().normalize();

        Path target = directory.resolve(storedName).normalize();

        if (!target.startsWith(directory)) {
            throw new RuntimeException("Invalid file path");
        }

        try {
            Files.createDirectories(directory);
            file.transferTo(target);

            VehicleDocument document = new VehicleDocument();
            document.setVehicle(vehicle);
            document.setDocumentType(documentType.toUpperCase());
            document.setOriginalFileName(originalName);
            document.setStoredFileName(storedName);
            document.setFilePath(target.toString());
            document.setContentType(contentType);
            document.setVerificationStatus("PENDING");

            return mapToResponse(documentRepository.save(document));

        } catch (IOException e) {
            throw new RuntimeException("Unable to upload document", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleDocumentResponse> getMyDocuments(
            Long vehicleId, String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new RuntimeException("Citizen not found"));

        VehicleRegistration vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        if (!vehicle.getCitizen().getUserId().equals(citizen.getUserId())) {
            throw new RuntimeException("Access denied");
        }

        return documentRepository
                .findByVehicleVehicleIdOrderByUploadedAtDesc(vehicleId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleDocumentResponse> getAllDocuments() {
        return documentRepository.findAllByOrderByUploadedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public VehicleDocumentResponse reviewDocument(
            Long documentId,
            VehicleDocumentReviewRequest request,
            String adminEmail) {

        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new RuntimeException("Only admin can review documents");
        }

        VehicleDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        String status = request.getVerificationStatus();

        if (status == null || !Set.of("APPROVED", "REJECTED")
                .contains(status.toUpperCase())) {
            throw new RuntimeException("Status must be APPROVED or REJECTED");
        }

        if (!"PENDING".equalsIgnoreCase(document.getVerificationStatus())) {
            throw new RuntimeException("Only pending documents can be reviewed");
        }

        if (request.getReviewRemarks() == null ||
                request.getReviewRemarks().isBlank()) {
            throw new RuntimeException("Review remarks are required");
        }

        document.setVerificationStatus(status.toUpperCase());
        document.setReviewedBy(adminEmail);
        document.setReviewRemarks(request.getReviewRemarks());
        document.setReviewedAt(LocalDateTime.now());

        return mapToResponse(documentRepository.save(document));
    }

    private VehicleDocumentResponse mapToResponse(VehicleDocument document) {

        VehicleDocumentResponse response = new VehicleDocumentResponse();

        response.setDocumentId(document.getDocumentId());
        response.setVehicleId(document.getVehicle().getVehicleId());
        response.setDocumentType(document.getDocumentType());
        response.setOriginalFileName(document.getOriginalFileName());
        response.setContentType(document.getContentType());
        response.setVerificationStatus(document.getVerificationStatus());
        response.setReviewedBy(document.getReviewedBy());
        response.setReviewRemarks(document.getReviewRemarks());
        response.setUploadedAt(document.getUploadedAt());
        response.setReviewedAt(document.getReviewedAt());

        return response;
    }
}
