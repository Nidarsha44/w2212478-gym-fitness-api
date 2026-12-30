package com.w2212478.gym_fitness_api.exception;

import org.springframework.http.HttpStatus;

/** JSON body returned for every error. */
public record ErrorResponse(int status, String error, String message) {

    static ErrorResponse of(HttpStatus status, String message) {
        return new ErrorResponse(status.value(), status.getReasonPhrase(), message);
    }
}
