package com.hackathon.creditcard.application.exception;

public class DownstreamServiceException extends RuntimeException {
    private final int statusCode;

    public DownstreamServiceException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
