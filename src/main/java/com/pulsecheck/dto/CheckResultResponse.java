package com.pulsecheck.dto;

import com.pulsecheck.entity.CheckResult;
import com.pulsecheck.entity.WebsiteStatus;

import java.time.LocalDateTime;

public record CheckResultResponse(
        Long id,
        WebsiteStatus status,
        Integer statusCode,
        Long responseTimeMs,
        String errorMessage,
        LocalDateTime checkedAt
) {

    public static CheckResultResponse from(CheckResult result){
        return new CheckResultResponse(
                result.getId(),
                result.getStatus(),
                result.getStatusCode(),
                result.getResponseTimeMs(),
                result.getErrorMessage(),
                result.getCheckedAt()
        );
    }
}
