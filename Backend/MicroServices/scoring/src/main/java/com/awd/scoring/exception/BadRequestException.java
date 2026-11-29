package com.awd.scoring.exception;

/** Invalid input that bean validation cannot check (pagination, limit, empty PATCH body). */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
