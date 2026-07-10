package com.hk.ticketbooking.app.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import org.springframework.validation.FieldError;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {

    private LocalDateTime timestamp;
    private int status;
    private String error; // NOT FOUND, BAD REQUEST
    private String message; // Summary
    private String path; // Failed URL
    private List<FieldError> fieldErrors; // Null when not an validation error

    @Getter
    @Builder
    public static class FieldError{
        private String field;
        private String message;
    }
}
