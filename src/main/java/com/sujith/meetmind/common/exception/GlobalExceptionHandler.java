package com.sujith.meetmind.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiError> handleDuplicateResources(DuplicateResourceException exception){
        ApiError apiError = new ApiError(HttpStatus.CONFLICT.value(),
                exception.getMessage(),LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(apiError);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationException(MethodArgumentNotValidException exception){
        String errorMsg = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(msg -> msg.getDefaultMessage())
                .findFirst()
                .orElse("Invalid Request");

        ApiError apiError = new ApiError(HttpStatus.BAD_REQUEST.value(), errorMsg, LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiError> handleInvalidCredentials(InvalidCredentialsException exception){
        ApiError apiError = new ApiError(HttpStatus.UNAUTHORIZED.value(),
                exception.getMessage(), LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(apiError);
    }
}
