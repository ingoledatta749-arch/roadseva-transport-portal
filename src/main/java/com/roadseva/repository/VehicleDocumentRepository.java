
package com.roadseva.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.VehicleDocument;

public interface VehicleDocumentRepository
        extends JpaRepository<VehicleDocument, Long> {

    List<VehicleDocument> findByVehicleVehicleIdOrderByUploadedAtDesc(
            Long vehicleId);

    List<VehicleDocument> findAllByOrderByUploadedAtDesc();
}
