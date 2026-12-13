package com.pulsecheck.dto;

import com.pulsecheck.entity.Website;
import com.pulsecheck.entity.WebsiteStatus;

import java.time.LocalDateTime;

public record WebsiteResponse(
        Long id,
        String name,
        String url,
        WebsiteStatus currentStatus,
        LocalDateTime createdAt
) {

    public static WebsiteResponse from(Website website) {
        return new WebsiteResponse(
                website.getId(),
                website.getName(),
                website.getUrl(),
                website.getCurrentStatus(),
                website.getCreatedAt()
        );
    }
}