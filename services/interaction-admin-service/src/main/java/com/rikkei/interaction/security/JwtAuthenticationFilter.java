package com.rikkei.interaction.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final SecretKey key;

    public JwtAuthenticationFilter(@Value("${app.jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader(HttpHeaders.AUTHORIZATION);
        String headerUserId = req.getHeader("X-User-Id");
        String gatewayRoles = req.getHeader("X-User-Roles");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            if (token.startsWith("Bearer ")) {
                token = token.substring(7).trim();
            }

            try {
                Claims claims = Jwts.parser()
                        .verifyWith(key)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                String subject = claims.getSubject();
                Long resolvedUserId = extractUserId(claims, headerUserId);
                List<SimpleGrantedAuthority> authorities = extractAuthorities(claims);
                if (authorities.isEmpty() && gatewayRoles != null && !gatewayRoles.isBlank()) {
                    authorities = parseRolesString(gatewayRoles);
                }

                String principal = resolvedUserId != null ? String.valueOf(resolvedUserId) : subject;
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(principal, null, authorities);

                Map<String, Object> details = new HashMap<>();
                if (resolvedUserId != null) {
                    details.put("userId", resolvedUserId);
                }
                if (subject != null) {
                    details.put("subject", subject);
                }
                auth.setDetails(details);

                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JwtException | IllegalArgumentException ex) {
                log.warn("JWT validation failed for {} {}: {}", req.getMethod(), req.getRequestURI(), ex.getMessage());
                SecurityContextHolder.clearContext();
            }
        } else if (headerUserId != null && !headerUserId.isBlank()) {
            Long resolvedUserId = tryParseLong(headerUserId);
            List<SimpleGrantedAuthority> authorities = parseRolesString(gatewayRoles);
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(headerUserId.trim(), null, authorities);

            if (resolvedUserId != null) {
                auth.setDetails(Map.of("userId", resolvedUserId));
            }
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        chain.doFilter(req, res);
    }

    private Long extractUserId(Claims claims, String headerUserId) {
        for (String keyName : List.of("userId", "id", "uid")) {
            Long parsed = tryParseLong(claims.get(keyName));
            if (parsed != null) {
                return parsed;
            }
        }
        Long fromSub = tryParseLong(claims.getSubject());
        if (fromSub != null) {
            return fromSub;
        }
        return tryParseLong(headerUserId);
    }

    private Long tryParseLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        String trimmed = String.valueOf(value).trim();
        return trimmed.matches("\\d+") ? Long.parseLong(trimmed) : null;
    }

    private List<SimpleGrantedAuthority> extractAuthorities(Claims claims) {
        Object rawRoles = claims.get("roles");
        if (rawRoles == null) {
            rawRoles = claims.get("role");
        }
        if (rawRoles instanceof Collection<?> collection) {
            List<SimpleGrantedAuthority> result = new ArrayList<>();
            for (Object item : collection) {
                String normalized = normalizeRole(String.valueOf(item));
                if (!normalized.isEmpty()) {
                    result.add(new SimpleGrantedAuthority(normalized));
                }
            }
            return result;
        }
        if (rawRoles != null) {
            return parseRolesString(String.valueOf(rawRoles));
        }
        return List.of();
    }

    private List<SimpleGrantedAuthority> parseRolesString(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split(","))
                .map(this::normalizeRole)
                .filter(role -> !role.isEmpty())
                .map(SimpleGrantedAuthority::new)
                .toList();
    }

    private String normalizeRole(String role) {
        String trimmed = role.trim().toUpperCase();
        if (trimmed.isEmpty()) {
            return "";
        }
        return trimmed.startsWith("ROLE_") ? trimmed : "ROLE_" + trimmed;
    }
}
