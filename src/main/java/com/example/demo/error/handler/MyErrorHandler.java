package com.example.demo.error.handler;

import com.example.demo.error.exception.EntityNotFoundException;
import com.example.demo.error.exception.ProcessOrderException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class MyErrorHandler {
    @ExceptionHandler
    public ResponseEntity<Map<String,String>> noResultHandler(EntityNotFoundException ex, WebRequest request) {
        Map<String,String> responseBody = new HashMap<>();
        responseBody.put("timestamp", String.valueOf(LocalDateTime.now()));
        responseBody.put("error", HttpStatus.NOT_FOUND.name());
        responseBody.put("message", ex.getMessage()!=null?ex.getMessage():"Entity with id "+request.getParameter("id") +" not found");
        responseBody.put("path", request.getDescription(false));
        return ResponseEntity.badRequest().body(responseBody);
    }

    @ExceptionHandler
    public ResponseEntity<Map<String,String>> processOrderHandler(ProcessOrderException ex, WebRequest request) {
        Map<String,String> responseBody = new HashMap<>();
        responseBody.put("timestamp", String.valueOf(LocalDateTime.now()));
        responseBody.put("error", HttpStatus.BAD_REQUEST.name());
        responseBody.put("message", ex.getMessage());
        responseBody.put("path", request.getDescription(false));
        return ResponseEntity.badRequest().body(responseBody);

    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> responseBody = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                responseBody.put("message", error.getDefaultMessage())
        );
        responseBody.put("timestamp", String.valueOf(LocalDateTime.now()));
        responseBody.put("error", HttpStatus.BAD_REQUEST.name());
        responseBody.put("path", request.getDescription(false));
        return ResponseEntity.badRequest().body(responseBody);
    }
}
