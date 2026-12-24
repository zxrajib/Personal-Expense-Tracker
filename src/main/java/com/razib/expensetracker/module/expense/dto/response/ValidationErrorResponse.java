package com.razib.expensetracker.module.expense.dto.response;

import java.util.Map;

public class ValidationErrorResponse extends ErrorResponse {

    private final Map<String, String> fieldErrors;

    public ValidationErrorResponse(
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
    ) {
        super(status, error, message, path);
        this.fieldErrors = fieldErrors;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}