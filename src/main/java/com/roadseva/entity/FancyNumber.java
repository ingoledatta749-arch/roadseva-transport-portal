
package com.roadseva.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "RS_FANCY_NUMBERS")
public class FancyNumber {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long fancyNumberId;

    @Column(name = "REGISTRATION_NUMBER", nullable = false, unique = true)
    private String registrationNumber;

    @Column(nullable = false)
    private String numberCategory;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal bookingFee;

    @Column(nullable = false)
    private String status;

    private LocalDateTime createdAt;

    @Version
    private Long version;

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = "AVAILABLE";
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getFancyNumberId() {
        return fancyNumberId;
    }

    public void setFancyNumberId(Long fancyNumberId) {
        this.fancyNumberId = fancyNumberId;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getNumberCategory() {
        return numberCategory;
    }

    public void setNumberCategory(String numberCategory) {
        this.numberCategory = numberCategory;
    }

    public BigDecimal getBookingFee() {
        return bookingFee;
    }

    public void setBookingFee(BigDecimal bookingFee) {
        this.bookingFee = bookingFee;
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

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
