
package com.roadseva.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class DrivingLicenceAppointmentRequest {

    private String appointmentType;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String rtoOffice;

    public String getAppointmentType() {
        return appointmentType;
    }

    public void setAppointmentType(String appointmentType) {
        this.appointmentType = appointmentType;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public LocalTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(LocalTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public String getRtoOffice() {
        return rtoOffice;
    }

    public void setRtoOffice(String rtoOffice) {
        this.rtoOffice = rtoOffice;
    }
}
