package com.gofix.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiErrorResponse {

    private final String status;
    private final String message;
    private final String code;
    private final LocalDateTime timestamp;
    private final Map<String, String> errors;

    public ApiErrorResponse(String status, String message, String code,
                            LocalDateTime timestamp, Map<String, String> errors) {
        this.status = status;
        this.message = message;
        this.code = code;
        this.timestamp = timestamp;
        this.errors = errors;
    }

    public static ApiErrorResponse of(String status, String message, String code,
                                      LocalDateTime timestamp, Map<String, String> errors) {
        return new ApiErrorResponse(status, message, code, timestamp, errors);
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getCode() {
        return code;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
