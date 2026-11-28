
package com.roadseva.service;

import java.util.List;

import com.roadseva.dto.RegistrationCertificateRequest;
import com.roadseva.dto.RegistrationCertificateResponse;

public interface RegistrationCertificateService {

    RegistrationCertificateResponse issueCertificate(
            Long vehicleId,
            RegistrationCertificateRequest request,
            String adminEmail);

    List<RegistrationCertificateResponse> getMyCertificates(String citizenEmail);

    List<RegistrationCertificateResponse> getAllCertificates();

    RegistrationCertificateResponse getCertificateById(
            Long certificateId,
            String citizenEmail);
}
