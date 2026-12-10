package com.recensepro.mobile.model;

import java.util.Map;

/** Miroir du GlobalExceptionHandler.ErrorResponse cote API (champ "errors" = validations par champ). */
public class ErrorResponse {
    private String timestamp;
    private int status;
    private String message;
    private String path;
    private Map<String, String> errors;

    public String getMessage() {
        return message;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
