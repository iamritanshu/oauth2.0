package com.amritanshu.auth.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class AdminApiKeyFilter extends OncePerRequestFilter {

    private static final String ADMIN_HEADER = "X-Admin-Key";

    private final AuthProperties authProperties;

    public AdminApiKeyFilter(AuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!request.getRequestURI().startsWith("/api/admin")) {
            filterChain.doFilter(request, response);
            return;
        }

        String apiKey = request.getHeader(ADMIN_HEADER);
        if (!authProperties.adminApiKey().equals(apiKey)) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"invalid_admin_key\",\"message\":\"Invalid admin API key\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
