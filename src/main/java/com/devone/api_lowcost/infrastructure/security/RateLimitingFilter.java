package com.devone.api_lowcost.infrastructure.security;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

@Component
@Order(1)
public class RateLimitingFilter implements Filter {

    private final int maxRequests;
    private final Duration window;
    private final ConcurrentHashMap<String, ConcurrentLinkedDeque<Instant>> requestLogs = new ConcurrentHashMap<>();

    public RateLimitingFilter(
            @Value("${api-lowcost.rate-limiting.max-requests:20}") int maxRequests,
            @Value("${api-lowcost.rate-limiting.window-seconds:60}") int windowSeconds
    ) {
        this.maxRequests = maxRequests;
        this.window = Duration.ofSeconds(windowSeconds);
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain filterChain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        if (shouldSkipRateLimiting(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientId = resolveClientId(request);
        if (isRateLimited(clientId)) {
            response.setStatus(429);
            response.setContentType("application/json");
            String json = String.format(
                "{\"timestamp\":\"%s\",\"status\":429,\"error\":\"TOO_MANY_REQUESTS\",\"message\":\"Rate limit exceeded. Try again later.\",\"path\":\"%s\"}",
                java.time.Instant.now().toString(), request.getRequestURI()
            );
            response.getWriter().write(json);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean shouldSkipRateLimiting(String path) {
        return path.equals("/api/v1/health")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs");
    }

    private String resolveClientId(HttpServletRequest request) {
        String apiKey = request.getHeader("X-API-Key");
        if (apiKey != null && !apiKey.isBlank()) {
            return "key:" + apiKey;
        }
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return "ip:" + xForwardedFor.split(",")[0].trim();
        }
        return "ip:" + request.getRemoteAddr();
    }

    private boolean isRateLimited(String clientId) {
        Instant now = Instant.now();
        ConcurrentLinkedDeque<Instant> timestamps = requestLogs.computeIfAbsent(
                clientId, k -> new ConcurrentLinkedDeque<>());

        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(now.minus(window))) {
                timestamps.pollFirst();
            }

            if (timestamps.size() >= maxRequests) {
                return true;
            }

            timestamps.addLast(now);
            return false;
        }
    }
}
