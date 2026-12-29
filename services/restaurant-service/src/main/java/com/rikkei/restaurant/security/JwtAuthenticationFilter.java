package com.rikkei.restaurant.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;
    private final JdbcTemplate jdbcTemplate;

    @Value("${app.internal.api-key:}")
    private String internalApiKey;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return HttpMethod.OPTIONS.matches(request.getMethod());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getRequestURI();
        if (path.startsWith("/api/v1/internal/")) {
            String apiKey = request.getHeader("X-Internal-Api-Key");
            if (isValidInternalKey(apiKey)) {
                var auth = new UsernamePasswordAuthenticationToken(
                        "internal-service",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_INTERNAL"))
                );
                SecurityContextHolder.getContext().setAuthentication(auth);
            } else {
                SecurityContextHolder.clearContext();
                log.warn("Invalid or missing X-Internal-Api-Key for {}", path);
            }
            filterChain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            try {
                Claims claims = jwtService.parseClaims(token);
                Long userId = jwtService.extractUserId(claims);
                String subject = claims.getSubject();
                if (userId == null && StringUtils.hasText(subject) && subject.contains("@")) {
                    userId = resolveUserIdByEmail(subject);
                }

                List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                for (String r : jwtService.extractRoles(claims)) {
                    if (!StringUtils.hasText(r)) {
                        continue;
                    }
                    String normalized = r.trim().toUpperCase();
                    if (!normalized.startsWith("ROLE_")) {
                        normalized = "ROLE_" + normalized;
                    }
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority(normalized);
                    if (!authorities.contains(authority)) {
                        authorities.add(authority);
                    }
                }

                Map<String, Object> principal = new HashMap<>();
                principal.put("userId", userId);
                principal.put("subject", subject);

                var auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception e) {
                log.warn("JWT validation failed: {} - {}", e.getClass().getSimpleName(), e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isValidInternalKey(String candidate) {
        if (!StringUtils.hasText(internalApiKey) || !StringUtils.hasText(candidate)) {
            return false;
        }
        byte[] expected = internalApiKey.getBytes(StandardCharsets.UTF_8);
        byte[] actual = candidate.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, actual);
    }

    private Long resolveUserIdByEmail(String email) {
        try {
            List<Long> ids = jdbcTemplate.query(
                    "SELECT id FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1",
                    (rs, rowNum) -> rs.getLong("id"),
                    email.trim()
            );
            return ids.isEmpty() ? null : ids.get(0);
        } catch (Exception e) {
            log.warn("Failed to resolve userId by email {}: {}", email, e.getMessage());
            return null;
        }
    }
}
