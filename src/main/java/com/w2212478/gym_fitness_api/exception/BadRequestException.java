package com.w2212478.gym_fitness_api.exception;

import org.springframework.http.HttpStatus;

/** The request itself is not acceptable (400). */
public class BadRequestException extends ApiException {

    public BadRequestException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
