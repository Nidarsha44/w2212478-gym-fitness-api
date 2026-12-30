package com.w2212478.gym_fitness_api.exception;

import org.springframework.http.HttpStatus;

/** The request is valid but clashes with the current data (409). */
public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
