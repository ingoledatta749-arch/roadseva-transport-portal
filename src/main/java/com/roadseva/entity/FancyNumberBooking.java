
package com.roadseva.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "RS_FANCY_NUMBER_BOOKINGS")
public class FancyNumberBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FANCY_NUMBER_ID", nullable = false)
    private FancyNumber fancyNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "VEHICLE_ID", nullable = false)
    private VehicleRegistration vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CITIZEN_ID", nullable = false)
    private User citizen;

    @Column(nullable = false)
    private String bookingStatus;

    private String remarks;

    private String reviewedBy;

    private LocalDateTime requestedAt;

    private LocalDateTime reviewedAt;

    @PrePersist
    public void prePersist() {
        if (bookingStatus == null) {
            bookingStatus = "PENDING";
        }
        if (requestedAt == null) {
            requestedAt = LocalDateTime.now();
        }
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public FancyNumber getFancyNumber() {
        return fancyNumber;
    }

    public void setFancyNumber(FancyNumber fancyNumber) {
        this.fancyNumber = fancyNumber;
    }

    public VehicleRegistration getVehicle() {
        return vehicle;
    }

    public void setVehicle(VehicleRegistration vehicle) {
        this.vehicle = vehicle;
    }

    public User getCitizen() {
        return citizen;
    }

    public void setCitizen(User citizen) {
        this.citizen = citizen;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(String bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}
