package com.vehicledealer.inventory.security.config;

import java.io.IOException;

import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException, ServletException {

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        // Using a simple JSON structure. In a real scenario, use RFC 7807 ProblemDetail
        // or your ErrorDTO
        String json = String.format(
                "{\"status\": 403, \"error\": \"Forbidden\", \"message\": \"%s\", \"path\": \"%s\"}",
                "Access Denied: You do not have permission to access this resource.",
                request.getRequestURI());

        response.getWriter().write(json);
    }
}
