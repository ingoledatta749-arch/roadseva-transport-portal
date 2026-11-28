
package com.roadseva.dto;

import java.time.LocalDate;

public class RegistrationCertificateRequest {

    private LocalDate validityDate;

    public LocalDate getValidityDate() {
        return validityDate;
    }

    public void setValidityDate(LocalDate validityDate) {
        this.validityDate = validityDate;
    }
}
