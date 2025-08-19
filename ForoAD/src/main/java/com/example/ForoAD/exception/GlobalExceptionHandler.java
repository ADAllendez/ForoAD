package com.example.ForoAD.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiError handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> fields.put(fe.getField(), fe.getDefaultMessage()));
        return new ApiError(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Solicitud inválida",
                "Revisa los campos enviados",
                req.getRequestURI(),
                fields
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ApiError handleConstraint(ConstraintViolationException ex, HttpServletRequest req) {
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(cv -> {
            String field = cv.getPropertyPath().toString();
            fields.put(field, cv.getMessage());
        });
        return new ApiError(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Solicitud inválida",
                "Revisa los parámetros enviados",
                req.getRequestURI(),
                fields
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ApiError handleAccess(AccessDeniedException ex, HttpServletRequest req) {
        return new ApiError(
                Instant.now(),
                HttpStatus.FORBIDDEN.value(),
                "Prohibido",
                "No tienes permisos para realizar esta acción",
                req.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ApiError handleResponseStatus(ResponseStatusException ex, HttpServletRequest req) {
        var status = ex.getStatusCode().value();
        return new ApiError(
                Instant.now(),
                status,
                ex.getStatusCode().toString(),
                ex.getReason() != null ? ex.getReason() : "Error",
                req.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(Exception.class)
    public ApiError handleGeneric(Exception ex, HttpServletRequest req) {

        return new ApiError(
                Instant.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Error interno",
                "Ocurrió un error inesperado",
                req.getRequestURI(),
                null
        );
    }
}