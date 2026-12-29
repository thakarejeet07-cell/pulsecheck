package com.pulsecheck.dto;

public record HttpCheckResult (
        Integer statusCode,
        Long responseTimeMs,
        String errorMessage
){
    public static HttpCheckResult success(int statusCode, long responseTimeMs) {
        return new HttpCheckResult(statusCode, responseTimeMs, null);
    }

    public static HttpCheckResult failure(String errorMessage, long responseTimeMs) {
        return new HttpCheckResult(null, responseTimeMs, errorMessage);
    }
}
