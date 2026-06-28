package com.securebank.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.securebank.common.ErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(AuthRateLimitFilter.class);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final long maxAttempts;
    private final long windowSeconds;

    public AuthRateLimitFilter(StringRedisTemplate redisTemplate,
                               ObjectMapper objectMapper,
                               @Value("${securebank.auth-rate-limit.max-attempts}") long maxAttempts,
                               @Value("${securebank.auth-rate-limit.window-seconds}") long windowSeconds) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.maxAttempts = maxAttempts;
        this.windowSeconds = windowSeconds;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !("POST".equalsIgnoreCase(request.getMethod())
                && (path.equals("/api/v1/auth/login") || path.equals("/api/v1/auth/register")));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String key = "auth-rate:" + request.getRemoteAddr() + ":" + request.getRequestURI();
        try {
            Long attempts = redisTemplate.opsForValue().increment(key);
            if (attempts != null && attempts == 1) {
                redisTemplate.expire(key, Duration.ofSeconds(windowSeconds));
            }
            if (attempts != null && attempts > maxAttempts) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                objectMapper.writeValue(response.getWriter(), ErrorResponse.of(
                        "Too many authentication attempts",
                        "AUTH_RATE_LIMITED",
                        request.getRequestURI()
                ));
                return;
            }
        } catch (RuntimeException ex) {
            log.warn("Auth rate limiting skipped because Redis is unavailable: {}", ex.getMessage());
        }
        filterChain.doFilter(request, response);
    }
}
