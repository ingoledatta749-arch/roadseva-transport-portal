
package com.roadseva.service;

import java.util.List;

import com.roadseva.dto.DrivingLicenceCertificateResponse;

public interface DrivingLicenceCertificateService {

    DrivingLicenceCertificateResponse issueCertificate(
            Long applicationId,
            String adminEmail);

    List<DrivingLicenceCertificateResponse> getMyCertificates(
            String citizenEmail);

    DrivingLicenceCertificateResponse getCertificateById(
            Long certificateId,
            String citizenEmail);

    List<DrivingLicenceCertificateResponse> getAllCertificates();
}
