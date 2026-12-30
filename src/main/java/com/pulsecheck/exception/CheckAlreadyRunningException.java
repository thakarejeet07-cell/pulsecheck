package com.pulsecheck.exception;

public class CheckAlreadyRunningException extends RuntimeException {

    public CheckAlreadyRunningException(String message) {
        super(message);
    }
}