
package com.roadseva.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "RS_DL_APPLICATIONS")
public class DrivingLicenceApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "APPLICATION_ID")
    private Long applicationId;

    @Column(name = "APPLICATION_TYPE", nullable = false)
    private String applicationType;

    @Column(name = "APPLICANT_NAME", nullable = false)
    private String applicantName;

    @Column(name = "DATE_OF_BIRTH", nullable = false)
    private LocalDate dateOfBirth;

    @Column(name = "ADDRESS", nullable = false)
    private String address;

    @Column(name = "RTO_OFFICE", nullable = false)
    private String rtoOffice;

    @Column(name = "VEHICLE_CLASS", nullable = false)
    private String vehicleClass;

    @Column(name = "STATUS", nullable = false)
    private String status;

    @Column(name = "SUBMITTED_AT")
    private LocalDateTime submittedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CITIZEN_ID", nullable = false)
    private User citizen;

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = "SUBMITTED";
        }

        if (submittedAt == null) {
            submittedAt = LocalDateTime.now();
        }
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public String getApplicationType() {
        return applicationType;
    }

    public void setApplicationType(String applicationType) {
        this.applicationType = applicationType;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRtoOffice() {
        return rtoOffice;
    }

    public void setRtoOffice(String rtoOffice) {
        this.rtoOffice = rtoOffice;
    }

    public String getVehicleClass() {
        return vehicleClass;
    }

    public void setVehicleClass(String vehicleClass) {
        this.vehicleClass = vehicleClass;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public User getCitizen() {
        return citizen;
    }

    public void setCitizen(User citizen) {
        this.citizen = citizen;
    }
}
