package com.telecom.plan.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(PlanNotFoundException.class)
    public ResponseEntity<Map<String,String>> handlePlanNotFound(
            PlanNotFoundException ex
    ){
        Map<String, String> response = Map.of(
                "error", ex.getMessage()
        );
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);

    }
}
