
package com.roadseva.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.roadseva.dto.DrivingLicenceDocumentResponse;

public interface DrivingLicenceDocumentService {

    DrivingLicenceDocumentResponse uploadDocument(
            Long applicationId,
            String documentType,
            MultipartFile file,
            String citizenEmail);

    List<DrivingLicenceDocumentResponse> getMyDocuments(
            Long applicationId,
            String citizenEmail);
}
