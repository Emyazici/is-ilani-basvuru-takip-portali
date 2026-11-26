package com.emyazici.jobportal.exception;

import org.springframework.http.HttpStatus;

// Bilerek fırlattığımız hataların tabanı: her biri kendi HTTP kodunu taşır
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
