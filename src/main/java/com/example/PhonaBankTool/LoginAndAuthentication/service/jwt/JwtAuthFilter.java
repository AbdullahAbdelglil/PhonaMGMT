package com.example.PhonaBankTool.LoginAndAuthentication.service.jwt;

import com.example.PhonaBankTool.UserAccess.UserManagement.service.PhUserSessionService;
import io.jsonwebtoken.*;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);
    private final PhUserSessionService phUserSessionService;

    // Public endpoints that don't require JWT authentication
    private static final List<String> PUBLIC_URLS = Arrays.asList(
            "/api/auth/login",
            "/actuator/health",
            "/actuator/info",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/error"
    );

    public JwtAuthFilter(JwtUtils jwtUtils, PhUserSessionService phUserSessionService) {
        this.jwtUtils = jwtUtils;
        this.phUserSessionService = phUserSessionService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        // Skip JWT validation for public endpoints
        return PUBLIC_URLS.stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Extract token from Authorization header
        String token = extractToken(request);

        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // Check if token is blacklisted (logged out)
            if (jwtUtils.isBlacklisted(token)) {
                logger.debug("Token is blacklisted");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"error\":\"Token has been revoked\"}");
                return;
            }

            // Validate token structure and expiration
            if (!jwtUtils.isTokenValid(token)) {
                logger.debug("Token is invalid or expired");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"error\":\"Session has been expired\"}");
                filterChain.doFilter(request, response);
                return;
            }

            // Skip if already authenticated
            if (SecurityContextHolder.getContext().getAuthentication() != null) {
                filterChain.doFilter(request, response);
                return;
            }

            // Parse and authenticate
            authenticateFromToken(token, request);

        } catch (ExpiredJwtException e) {
            log.debug("Token expired: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"Token has been expired\"}");
            endCurrentUserSessionGracefully(e.getClaims().get("sessionId").toString());
            return;
        } catch (MalformedJwtException e) {
            log.debug("Malformed token: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"Token has been malformed\"}");
            return;
        } catch (Exception e) {
            log.debug("Token validation failed: {}", e.getMessage());
            endCurrentUserSessionGracefully(token);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"Token validation failed\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    private void authenticateFromToken(String token, HttpServletRequest request) {
        Claims claims = jwtUtils.parseClaims(token);
        String username = claims.getSubject();

        if (username == null) {
            logger.debug("Token has no subject");
            return;
        }

        List<String> roles = claims.get("roles", List.class);
        if (roles == null) {
            roles = Collections.emptyList();
        }

        Collection<GrantedAuthority> authorities = roles.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(username, null, authorities);

        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authToken);
        logger.debug("Successfully authenticated user: " + username);
    }

    private void endCurrentUserSessionGracefully(String sessionId) {
        phUserSessionService.deactivateUserSession(sessionId);
    }
}