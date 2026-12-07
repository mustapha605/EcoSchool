package com.awd.scoring.exception;

/** A remote microservice (MS2 challenge) cannot be reached: returned as 503 by the circuit breaker fallback. */
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String message) {
        super(message);
    }
}
