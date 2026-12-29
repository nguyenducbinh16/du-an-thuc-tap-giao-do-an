package com.rikkei.authuser.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return HttpMethod.OPTIONS.matches(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            if (StringUtils.hasText(token)) {
                try {
                    Claims claims = jwtTokenProvider.parseClaims(token);
                    String email = claims.getSubject();
                    List<SimpleGrantedAuthority> authorities = extractAuthorities(claims);

                    if (StringUtils.hasText(email)) {
                        var auth = new UsernamePasswordAuthenticationToken(email, null, authorities);
                        Object rawUserId = claims.get("userId");
                        if (rawUserId != null) {
                            auth.setDetails(rawUserId);
                        }
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                } catch (Exception ex) {
                    log.warn("JWT validation failed: {} - {}", ex.getClass().getSimpleName(), ex.getMessage());
                    SecurityContextHolder.clearContext();
                }
            }
        }
        filterChain.doFilter(request, response);
    }

    private List<SimpleGrantedAuthority> extractAuthorities(Claims claims) {
        List<SimpleGrantedAuthority> result = new ArrayList<>();
        Object rolesObj = claims.get("roles");
        if (rolesObj instanceof List<?> list) {
            for (Object item : list) {
                addAuthority(result, item == null ? null : String.valueOf(item));
            }
        }
        String role = claims.get("role", String.class);
        addAuthority(result, role);
        return result;
    }

    private void addAuthority(List<SimpleGrantedAuthority> target, String rawRole) {
        if (!StringUtils.hasText(rawRole)) {
            return;
        }
        String normalized = rawRole.trim().toUpperCase();
        if (!normalized.startsWith("ROLE_")) {
            normalized = "ROLE_" + normalized;
        }
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(normalized);
        if (!target.contains(authority)) {
            target.add(authority);
        }
    }
}
