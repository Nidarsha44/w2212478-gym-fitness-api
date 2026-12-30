package com.w2212478.gym_fitness_api.exception;

import org.springframework.http.HttpStatus;

/** Parent of all errors the API reports on purpose. Each subclass decides its own HTTP status. */
public abstract class ApiException extends RuntimeException {

    protected ApiException(String message) {
        super(message);
    }

    public abstract HttpStatus getStatus();
}
