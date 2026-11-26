
package com.roadseva.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "RS_DL_CERTIFICATES")
public class DrivingLicenceCertificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long certificateId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "APPLICATION_ID", nullable = false, unique = true)
    private DrivingLicenceApplication application;

    @Column(nullable = false, unique = true)
    private String certificateNumber;

    private LocalDate issueDate;

    private String certificateStatus;

    private String issuedBy;

    private LocalDateTime issuedAt;

    @PrePersist
    public void onCreate() {
        if (issueDate == null) {
            issueDate = LocalDate.now();
        }

        if (certificateStatus == null) {
            certificateStatus = "ACTIVE";
        }

        if (issuedAt == null) {
            issuedAt = LocalDateTime.now();
        }
    }

    public Long getCertificateId() {
        return certificateId;
    }

    public void setCertificateId(Long certificateId) {
        this.certificateId = certificateId;
    }

    public DrivingLicenceApplication getApplication() {
        return application;
    }

    public void setApplication(DrivingLicenceApplication application) {
        this.application = application;
    }

    public String getCertificateNumber() {
        return certificateNumber;
    }

    public void setCertificateNumber(String certificateNumber) {
        this.certificateNumber = certificateNumber;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public String getCertificateStatus() {
        return certificateStatus;
    }

    public void setCertificateStatus(String certificateStatus) {
        this.certificateStatus = certificateStatus;
    }

    public String getIssuedBy() {
        return issuedBy;
    }

    public void setIssuedBy(String issuedBy) {
        this.issuedBy = issuedBy;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }
}
