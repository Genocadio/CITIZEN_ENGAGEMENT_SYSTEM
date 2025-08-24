package com.genoyves.ces.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleResourceNotFound(ResourceNotFoundException ex, WebRequest request) {
        Map<String, Object> body = createErrorBody(
                "RESOURCE_NOT_FOUND",
                "Resource Not Found",
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value(),
                request
        );
        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuthenticationException(AuthenticationException ex, WebRequest request) {
        System.err.println("Authentication Exception: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
        ex.printStackTrace();

        Map<String, Object> body = createErrorBody(
                "AUTHENTICATION_FAILED",
                "Authentication Failed",
                "Invalid credentials or authentication token",
                HttpStatus.UNAUTHORIZED.value(),
                request
        );
        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Object> handleBadCredentials(BadCredentialsException ex, WebRequest request) {
        System.err.println("Bad Credentials Exception: " + ex.getMessage());

        Map<String, Object> body = createErrorBody(
                "INVALID_CREDENTIALS",
                "Invalid Credentials",
                "Username or password is incorrect",
                HttpStatus.UNAUTHORIZED.value(),
                request
        );
        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(InsufficientAuthenticationException.class)
    public ResponseEntity<Object> handleInsufficientAuthentication(InsufficientAuthenticationException ex, WebRequest request) {
        System.err.println("Insufficient Authentication Exception: " + ex.getMessage());
        ex.printStackTrace();

        Map<String, Object> body = createErrorBody(
                "INSUFFICIENT_AUTHENTICATION",
                "Authentication Required",
                "Full authentication is required to access this resource. Please provide a valid JWT token.",
                HttpStatus.UNAUTHORIZED.value(),
                request
        );
        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
        System.err.println("Access Denied Exception: " + ex.getMessage());
        ex.printStackTrace();

        Map<String, Object> body = createErrorBody(
                "ACCESS_DENIED",
                "Access Denied",
                "You don't have permission to access this resource",
                HttpStatus.FORBIDDEN.value(),
                request
        );
        return new ResponseEntity<>(body, HttpStatus.FORBIDDEN);
    }

    // JWT-specific exception handlers
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<Object> handleExpiredJwtException(ExpiredJwtException ex, WebRequest request) {
        System.err.println("Expired JWT Exception: " + ex.getMessage());

        Map<String, Object> body = createErrorBody(
                "TOKEN_EXPIRED",
                "Token Expired",
                "The provided JWT token has expired",
                HttpStatus.UNAUTHORIZED.value(),
                request
        );
        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(MalformedJwtException.class)
    public ResponseEntity<Object> handleMalformedJwtException(MalformedJwtException ex, WebRequest request) {
        System.err.println("Malformed JWT Exception: " + ex.getMessage());

        Map<String, Object> body = createErrorBody(
                "INVALID_TOKEN",
                "Invalid Token",
                "The provided JWT token is malformed",
                HttpStatus.UNAUTHORIZED.value(),
                request
        );
        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<Object> handleSignatureException(SignatureException ex, WebRequest request) {
        System.err.println("JWT Signature Exception: " + ex.getMessage());

        Map<String, Object> body = createErrorBody(
                "INVALID_TOKEN_SIGNATURE",
                "Invalid Token Signature",
                "The JWT token signature is invalid",
                HttpStatus.UNAUTHORIZED.value(),
                request
        );
        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<Object> handleJwtException(JwtException ex, WebRequest request) {
        System.err.println("JWT Exception: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());

        Map<String, Object> body = createErrorBody(
                "JWT_ERROR",
                "JWT Processing Error",
                "Error processing JWT token: " + ex.getMessage(),
                HttpStatus.UNAUTHORIZED.value(),
                request
        );
        return new ResponseEntity<>(body, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationException(MethodArgumentNotValidException ex, WebRequest request) {
        System.err.println("Validation Exception: " + ex.getMessage());

        Map<String, Object> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        Map<String, Object> body = createErrorBody(
                "VALIDATION_FAILED",
                "Validation Failed",
                "One or more fields have invalid values",
                HttpStatus.BAD_REQUEST.value(),
                request
        );
        body.put("fieldErrors", errors);

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request) {
        System.err.println("Illegal Argument Exception: " + ex.getMessage());

        Map<String, Object> body = createErrorBody(
                "INVALID_ARGUMENT",
                "Invalid Argument",
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                request
        );
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Object> handleIllegalStateException(IllegalStateException ex, WebRequest request) {
        System.err.println("Illegal State Exception: " + ex.getMessage());
        ex.printStackTrace();

        Map<String, Object> body = createErrorBody(
                "INVALID_STATE",
                "Invalid Operation",
                ex.getMessage(),
                HttpStatus.CONFLICT.value(),
                request
        );
        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Object> handleRuntimeException(RuntimeException ex, WebRequest request) {
        // Log the full exception for debugging
        System.err.println("Unhandled RuntimeException: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
        ex.printStackTrace();

        Map<String, Object> body = createErrorBody(
                "RUNTIME_ERROR",
                "Operation Failed",
                ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                request
        );
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleAll(Exception ex, WebRequest request) {
        // Log the full exception for debugging
        System.err.println("Unhandled Exception: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
        ex.printStackTrace();

        Map<String, Object> body = createErrorBody(
                "UNEXPECTED_ERROR",
                "Unexpected Error",
                "An unexpected error occurred while processing your request",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                request
        );
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private Map<String, Object> createErrorBody(String errorCode, String error, String message, int status, WebRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status);
        body.put("errorCode", errorCode);
        body.put("error", error);
        body.put("message", message);
        body.put("path", extractPath(request));
        return body;
    }

    private String extractPath(WebRequest request) {
        try {
            if (request instanceof org.springframework.web.context.request.ServletWebRequest) {
                HttpServletRequest httpRequest = ((org.springframework.web.context.request.ServletWebRequest) request).getRequest();
                return httpRequest.getRequestURI();
            }
            return request.getDescription(false);
        } catch (Exception e) {
            return "unknown";
        }
    }
}