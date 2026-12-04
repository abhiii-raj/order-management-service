package com.abhiraj.notification_service.exception;

import org.apache.catalina.connector.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotificatioNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotificationNotFoundException(NotificatioNotFoundException exception){
        Map<String, String> error = new HashMap<>();
        error.put("message", exception.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception){
        Map<String, String> error = new HashMap<>();
        exception.getBindingResult()
                .getFieldErrors()
                .forEach(fieldError ->
                        error.putIfAbsent(
                                fieldError.getField(),
                                fieldError.getDefaultMessage()
                        ));

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String,String>> handleInvalidRequestBody(HttpMessageNotReadableException exception){
        Map<String, String> error = new HashMap<>();
        error.put("message", "Invalid request body or enum value");
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,String>> handleGlobalException(Exception exception){
        Map<String,String> error = new HashMap<>();
        error.put("message", "Something went wrong");
        return ResponseEntity.badRequest().body(error);
    }
}
