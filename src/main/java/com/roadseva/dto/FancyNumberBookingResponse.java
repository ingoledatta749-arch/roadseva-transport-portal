
package com.roadseva.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FancyNumberBookingResponse {

    private Long bookingId;
    private Long fancyNumberId;
    private String registrationNumber;
    private String numberCategory;
    private BigDecimal bookingFee;
    private Long vehicleId;
    private String vehicleOwner;
    private String bookingStatus;
    private String remarks;
    private String reviewedBy;
    private LocalDateTime requestedAt;
    private LocalDateTime reviewedAt;

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public Long getFancyNumberId() { return fancyNumberId; }
    public void setFancyNumberId(Long fancyNumberId) { this.fancyNumberId = fancyNumberId; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }

    public String getNumberCategory() { return numberCategory; }
    public void setNumberCategory(String numberCategory) { this.numberCategory = numberCategory; }

    public BigDecimal getBookingFee() { return bookingFee; }
    public void setBookingFee(BigDecimal bookingFee) { this.bookingFee = bookingFee; }

    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }

    public String getVehicleOwner() { return vehicleOwner; }
    public void setVehicleOwner(String vehicleOwner) { this.vehicleOwner = vehicleOwner; }

    public String getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }

    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
}
