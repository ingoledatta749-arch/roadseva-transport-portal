

package com.roadseva.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.roadseva.dto.VehicleDocumentResponse;
import com.roadseva.dto.VehicleDocumentReviewRequest;

public interface VehicleDocumentService {

    VehicleDocumentResponse uploadDocument(
            Long vehicleId,
            String documentType,
            MultipartFile file,
            String citizenEmail);

    List<VehicleDocumentResponse> getMyDocuments(
            Long vehicleId,
            String citizenEmail);

    List<VehicleDocumentResponse> getAllDocuments();

    VehicleDocumentResponse reviewDocument(
            Long documentId,
            VehicleDocumentReviewRequest request,
            String adminEmail);
}
