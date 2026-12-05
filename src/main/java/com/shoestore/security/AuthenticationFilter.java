package com.shoestore.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shoestore.entity.JwtToken;
import com.shoestore.entity.User;
import com.shoestore.repository.JwtTokenRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class AuthenticationFilter extends OncePerRequestFilter {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AuthenticationFilter.class);

    private final JwtUtil jwtUtil;
    private final JwtTokenRepository jwtTokenRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AuthenticationFilter(JwtUtil jwtUtil, JwtTokenRepository jwtTokenRepository) {
        this.jwtUtil = jwtUtil;
        this.jwtTokenRepository = jwtTokenRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        // Extract token from Cookie or Authorization header
        String token = extractToken(request);

        if (token != null && jwtUtil.isTokenValid(token)) {
            String tokenUsername = jwtUtil.extractUsername(token);
            String tokenRole = jwtUtil.extractRole(token);

            // Check if token exists in database and is not expired
            Optional<JwtToken> dbTokenOpt = jwtTokenRepository.findByTokenWithUser(token);
            if (dbTokenOpt.isPresent()) {
                JwtToken dbToken = dbTokenOpt.get();
                if (dbToken.getExpiresAt().isAfter(LocalDateTime.now())) {
                    User user = dbToken.getUser();
                    if (user != null
                            && tokenUsername != null
                            && tokenRole != null
                            && tokenUsername.equals(user.getUsername())
                            && tokenRole.equals(user.getRole().name())) {
                        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + tokenRole);
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(user, token, Collections.singletonList(authority));
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        request.setAttribute("currentToken", token);
                    } else {
                        log.warn("JWT claims mismatch with database user for path {}", path);
                        SecurityContextHolder.clearContext();
                    }
                } else {
                    log.warn("Token expired in database for user");
                    SecurityContextHolder.clearContext();
                }
            } else {
                log.warn("Token not found in jwt_tokens table");
                SecurityContextHolder.clearContext();
            }
        } else if (token != null) {
            log.warn("Invalid or expired JWT token presented for path {}", path);
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        // 1. Check cookies
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("jwt".equals(cookie.getName()) || "token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        // 2. Check Authorization Header
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return null;
    }
}
