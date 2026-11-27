
package com.roadseva.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "RS_VEHICLE_REGISTRATIONS",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "UK_RS_VEHICLE_REG_NO",
            columnNames = "REGISTRATION_NUMBER"
        ),
        @UniqueConstraint(
            name = "UK_RS_VEHICLE_CHASSIS",
            columnNames = "CHASSIS_NUMBER"
        )
    }
)
public class VehicleRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "VEHICLE_ID")
    private Long vehicleId;

    @Column(name = "REGISTRATION_NUMBER", nullable = false, length = 20)
    private String registrationNumber;

    @Column(name = "VEHICLE_TYPE", nullable = false, length = 50)
    private String vehicleType;

    @Column(name = "VEHICLE_MAKE", nullable = false, length = 100)
    private String vehicleMake;

    @Column(name = "VEHICLE_MODEL", nullable = false, length = 100)
    private String vehicleModel;

    @Column(name = "FUEL_TYPE", nullable = false, length = 30)
    private String fuelType;

    @Column(name = "CHASSIS_NUMBER", nullable = false, length = 50)
    private String chassisNumber;

    @Column(name = "ENGINE_NUMBER", nullable = false, length = 50)
    private String engineNumber;

    @Column(name = "MANUFACTURING_DATE")
    private LocalDate manufacturingDate;

    @Column(name = "REGISTRATION_DATE")
    private LocalDate registrationDate;

    @Column(name = "RTO_OFFICE", nullable = false, length = 100)
    private String rtoOffice;

    @Column(name = "OWNER_NAME", nullable = false, length = 150)
    private String ownerName;

    @Column(name = "STATUS", nullable = false, length = 30)
    private String status;

    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CITIZEN_ID", nullable = false)
    private User citizen;

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = "PENDING";
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getVehicleMake() {
        return vehicleMake;
    }

    public void setVehicleMake(String vehicleMake) {
        this.vehicleMake = vehicleMake;
    }

    public String getVehicleModel() {
        return vehicleModel;
    }

    public void setVehicleModel(String vehicleModel) {
        this.vehicleModel = vehicleModel;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public String getChassisNumber() {
        return chassisNumber;
    }

    public void setChassisNumber(String chassisNumber) {
        this.chassisNumber = chassisNumber;
    }

    public String getEngineNumber() {
        return engineNumber;
    }

    public void setEngineNumber(String engineNumber) {
        this.engineNumber = engineNumber;
    }

    public LocalDate getManufacturingDate() {
        return manufacturingDate;
    }

    public void setManufacturingDate(LocalDate manufacturingDate) {
        this.manufacturingDate = manufacturingDate;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public String getRtoOffice() {
        return rtoOffice;
    }

    public void setRtoOffice(String rtoOffice) {
        this.rtoOffice = rtoOffice;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public User getCitizen() {
        return citizen;
    }

    public void setCitizen(User citizen) {
        this.citizen = citizen;
    }
}
