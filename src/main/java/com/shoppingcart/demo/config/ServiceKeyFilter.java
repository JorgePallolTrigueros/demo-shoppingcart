package com.shoppingcart.demo.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Profile("externo")
public class ServiceKeyFilter extends OncePerRequestFilter {
    private final byte[] key;

    public ServiceKeyFilter(@Value("${SERVICE_KEY}") String value) {
        if (value.isBlank()) throw new IllegalStateException("Falta configurar SERVICE_KEY");
        this.key = value.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        var header = request.getHeader("X-Service-Key");
        if (!CorsUtils.isPreFlightRequest(request)
                && (header == null || !MessageDigest.isEqual(key, header.getBytes(StandardCharsets.UTF_8)))) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        chain.doFilter(request, response);
    }
}
