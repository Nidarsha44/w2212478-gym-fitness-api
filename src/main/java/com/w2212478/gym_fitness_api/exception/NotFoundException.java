package com.w2212478.gym_fitness_api.exception;

import org.springframework.http.HttpStatus;

/** The requested ID does not exist (404). */
public class NotFoundException extends ApiException {

    public NotFoundException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
