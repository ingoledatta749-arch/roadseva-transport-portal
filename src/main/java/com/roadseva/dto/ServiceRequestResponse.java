
package com.roadseva.dto;

import java.time.LocalDateTime;

public class ServiceRequestResponse {

    private Long requestId;
    private String title;
    private String description;
    private String category;
    private String location;
    private String status;
    private LocalDateTime createdAt;
    private Long citizenId;

    public ServiceRequestResponse() {
    }

    public ServiceRequestResponse(
            Long requestId,
            String title,
            String description,
            String category,
            String location,
            String status,
            LocalDateTime createdAt,
            Long citizenId) {

        this.requestId = requestId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.status = status;
        this.createdAt = createdAt;
        this.citizenId = citizenId;
    }

    public Long getRequestId() {
        return requestId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getLocation() {
        return location;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getCitizenId() {
        return citizenId;
    }
}
