package com.ra.advice;

import com.ra.model.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    // 1) Validation DTO (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(fe ->
                errors.put(fe.getField(), fe.getDefaultMessage())
        );

        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(
                ApiResponse.builder()
                        .success(false)
                        .message("Validation failed")
                        .data(null)
                        .errors(errors)
                        .httpStatus(status.value())
                        .build()
        );
    }

    // 2) Runtime lỗi nghiệp vụ: trùng title, not found...
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntime(RuntimeException e) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(
                ApiResponse.builder()
                        .success(false)
                        .message(e.getMessage())
                        .data(null)
                        .errors(null)
                        .httpStatus(status.value())
                        .build()
        );
    }

    // 3) Lỗi server
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleOther(Exception e) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(status).body(
                ApiResponse.builder()
                        .success(false)
                        .message("Internal Server Error")
                        .data(null)
                        .errors(null)
                        .httpStatus(status.value())
                        .build()
        );
    }
}
