
package com.ecommerce.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Get Authorization header
        String authHeader = request.getHeader("Authorization");

        // Check whether Bearer token is present
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("JWT token missing or Bearer prefix not found");

            filterChain.doFilter(request, response);
            return;
        }

        // Extract JWT from Authorization header
        String token = authHeader.substring(7);

        System.out.println("JWT token received");

        try {
            // Extract email after validating the token
            String email = jwtService.extractEmail(token);

            System.out.println("JWT email: " + email);

            // Check whether authentication is already present
            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                Collections.emptyList()
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                System.out.println("Authentication set successfully");
            }

        } catch (JwtException | IllegalArgumentException ex) {

            // Clear authentication if token is invalid or expired
            SecurityContextHolder.clearContext();

            System.out.println("JWT validation failed: " + ex.getMessage());

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired JWT token"
            );

            return;
        }

        // Continue to the next filter
        filterChain.doFilter(request, response);
    }
}
