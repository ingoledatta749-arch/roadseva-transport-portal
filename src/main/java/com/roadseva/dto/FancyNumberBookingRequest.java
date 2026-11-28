
package com.roadseva.dto;

public class FancyNumberBookingRequest {

    private Long fancyNumberId;
    private Long vehicleId;

    public Long getFancyNumberId() {
        return fancyNumberId;
    }

    public void setFancyNumberId(Long fancyNumberId) {
        this.fancyNumberId = fancyNumberId;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }
}
