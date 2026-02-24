package com.paysyslabstest.discountCalculationEngine.exception;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.paysyslabstest.discountCalculationEngine.utils.ApiResponse;

import tools.jackson.databind.exc.InvalidFormatException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error
                -> errors.put(error.getField(), error.getDefaultMessage())
        );

        return new ResponseEntity<>(
                ApiResponse.error("Validation failed", errors),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<String>> handleJsonParseException(
            HttpMessageNotReadableException ex) {

        String message = "Invalid request format";

        if (ex.getCause() instanceof InvalidFormatException formatException) {

            if (formatException.getTargetType().isEnum()) {

                String fieldName = formatException.getPath().get(0).getPropertyName();
                Object[] enumValues = formatException.getTargetType().getEnumConstants();

                message = "Invalid value for field '" + fieldName
                        + "'. Allowed values are: " + Arrays.toString(enumValues);
            }
        }

        return new ResponseEntity<>(
                ApiResponse.error(message, null),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        return new ResponseEntity<>(
                ApiResponse.error(ex.getMessage(), null),
                HttpStatus.NOT_FOUND
        );
    }

    @ExceptionHandler(Exception.class)

    public ResponseEntity<ApiResponse<Void>> handleAllExceptions(Exception ex) {
        if (ex instanceof RuntimeException) {
            return new ResponseEntity<>(ApiResponse.error(ex.getMessage(), null),
                    HttpStatus.BAD_REQUEST);
        }
        if (ex instanceof NoHandlerFoundException || ex instanceof NoResourceFoundException) {
            return new ResponseEntity<>(ApiResponse.error("API endpoint not found", null),
                    HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(ApiResponse.error("An unexpected error occurred: " + ex.getMessage(), null),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
