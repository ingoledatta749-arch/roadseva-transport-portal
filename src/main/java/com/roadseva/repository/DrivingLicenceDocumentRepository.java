
package com.roadseva.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.DrivingLicenceDocument;

public interface DrivingLicenceDocumentRepository
        extends JpaRepository<DrivingLicenceDocument, Long> {

    List<DrivingLicenceDocument>
        findByApplicationApplicationIdOrderByUploadedAtDesc(
                Long applicationId);

    List<DrivingLicenceDocument> findAllByOrderByUploadedAtDesc();
}
