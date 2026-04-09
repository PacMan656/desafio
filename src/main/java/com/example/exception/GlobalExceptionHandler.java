package com.example.exception;

import com.example.dto.ApiErrorDTO;
import com.example.dto.ApiResponseDTO;
import jakarta.validation.ConstraintViolationException;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<@NotNull ApiResponseDTO<Void>> handleBusinessException(BusinessException ex) {
        ApiErrorDTO error = new ApiErrorDTO("BUSINESS_ERROR", ex.getMessage(), null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponseDTO.failure(error));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<@NotNull ApiResponseDTO<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> details = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            details.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ApiErrorDTO error = new ApiErrorDTO(
                "VALIDATION_ERROR",
                "Validation failed",
                details
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponseDTO.failure(error));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<@NotNull ApiResponseDTO<Void>> handleConstraintViolation(ConstraintViolationException ex) {
        ApiErrorDTO error = new ApiErrorDTO(
                "VALIDATION_ERROR",
                "Constraint validation failed",
                null
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponseDTO.failure(error));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<@NotNull ApiResponseDTO<Void>> handleNotReadable(HttpMessageNotReadableException ex) {
        ApiErrorDTO error = new ApiErrorDTO(
                "MALFORMED_REQUEST",
                "Request body is invalid or malformed",
                null
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponseDTO.failure(error));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<@NotNull ApiResponseDTO<Void>> handleGenericException(Exception ex) {
        ApiErrorDTO error = new ApiErrorDTO(
                "INTERNAL_ERROR",
                "Unexpected internal error",
                null
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponseDTO.failure(error));
    }
}
