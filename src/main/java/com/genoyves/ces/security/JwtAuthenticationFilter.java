package com.genoyves.ces.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.genoyves.ces.service.UserService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserService userService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        // Skip JWT validation for public endpoints
        String path = request.getRequestURI();
        if (isPublicEndpoint(path)) {
            chain.doFilter(request, response);
            return;
        }

        final String authorizationHeader = request.getHeader("Authorization");

        // For protected endpoints, require Authorization header
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            System.err.println("Missing or invalid Authorization header for protected path: " + path);
            handleAuthenticationError(response, "MISSING_TOKEN", "Authorization header is missing or invalid", HttpStatus.UNAUTHORIZED);
            return;
        }

        String jwt = authorizationHeader.substring(7);
        String username = null;

        try {
            username = jwtUtil.extractUsername(jwt);
        } catch (ExpiredJwtException e) {
            System.err.println("JWT token expired: " + e.getMessage());
            handleAuthenticationError(response, "TOKEN_EXPIRED", "JWT token has expired", HttpStatus.UNAUTHORIZED);
            return;
        } catch (MalformedJwtException e) {
            System.err.println("Malformed JWT token: " + e.getMessage());
            handleAuthenticationError(response, "INVALID_TOKEN", "JWT token is malformed", HttpStatus.UNAUTHORIZED);
            return;
        } catch (SignatureException e) {
            System.err.println("Invalid JWT signature: " + e.getMessage());
            handleAuthenticationError(response, "INVALID_SIGNATURE", "JWT token signature is invalid", HttpStatus.UNAUTHORIZED);
            return;
        } catch (JwtException e) {
            System.err.println("JWT processing error: " + e.getMessage());
            handleAuthenticationError(response, "JWT_ERROR", "Error processing JWT token", HttpStatus.UNAUTHORIZED);
            return;
        } catch (Exception e) {
            System.err.println("Unexpected error during JWT processing: " + e.getMessage());
            e.printStackTrace();
            handleAuthenticationError(response, "AUTHENTICATION_ERROR", "Authentication failed", HttpStatus.UNAUTHORIZED);
            return;
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                UserDetails userDetails = userService.loadUserByUsername(username);

                if (jwtUtil.validateToken(jwt, userDetails.getUsername())) {
                    UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    usernamePasswordAuthenticationToken
                            .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                } else {
                    System.err.println("JWT token validation failed for user: " + username);
                    handleAuthenticationError(response, "INVALID_TOKEN", "JWT token is invalid", HttpStatus.UNAUTHORIZED);
                    return;
                }
            } catch (Exception e) {
                System.err.println("Error loading user details: " + e.getMessage());
                e.printStackTrace();
                handleAuthenticationError(response, "USER_NOT_FOUND", "User not found or invalid", HttpStatus.UNAUTHORIZED);
                return;
            }
        }

        chain.doFilter(request, response);
    }

   private boolean isPublicEndpoint(String path) {
       return path.startsWith("/api/auth/login") ||
              path.startsWith("/api/auth/register") ||
              path.startsWith("/api/auth/refresh") || // Add this line
              path.equals("/api/users/register") ||
              path.startsWith("/api/public/") ||
               path.startsWith("/api/export/") ||
               path.startsWith("/api/ussd/");
   }
    private void handleAuthenticationError(HttpServletResponse response, String errorCode, String message, HttpStatus status)
            throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");

        Map<String, Object> errorBody = new HashMap<>();
        errorBody.put("timestamp", LocalDateTime.now().toString());
        errorBody.put("status", status.value());
        errorBody.put("errorCode", errorCode);
        errorBody.put("error", status.getReasonPhrase());
        errorBody.put("message", message);

        response.getWriter().write(objectMapper.writeValueAsString(errorBody));
    }
}