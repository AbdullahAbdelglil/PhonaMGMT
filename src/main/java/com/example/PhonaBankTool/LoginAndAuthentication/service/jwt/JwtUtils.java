package com.example.PhonaBankTool.LoginAndAuthentication.service.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.security.Key;
import java.util.Collection;
import java.util.Date;

@Component
public class JwtUtils {

    private static final Logger log = LoggerFactory.getLogger(JwtUtils.class);

    private final Key key;
    private final long expirationMillis;
    private final TokenBlacklistService blacklistService;

    public JwtUtils(
            @Value("${security.jwt.base64-secret}") String base64Secret,
            @Value("${security.jwt.expiration-ms}") long expirationMillis,
            TokenBlacklistService blacklistService) {

        if (!StringUtils.hasText(base64Secret)) {
            throw new IllegalStateException("JWT secret is not configured (security.jwt.base64-secret)");
        }

        this.key = Keys.hmacShaKeyFor(io.jsonwebtoken.io.Decoders.BASE64.decode(base64Secret));
        this.expirationMillis = expirationMillis;
        this.blacklistService = blacklistService;

        log.info("JWT Utils initialized with expiration: {} ms ({} hours)",
                expirationMillis, expirationMillis / 3600000.0);
    }

    /**
     * Generate JWT token with user details and authorities
     */
    public String generateToken(String userId, String title, Long sessionId,
                                Collection<? extends GrantedAuthority> authorities) {
        long now = System.currentTimeMillis();
        Date expirationDate = new Date(now + expirationMillis);

        String token = Jwts.builder()
                .setSubject(userId)
                .claim("title", title)
                .claim("roles", authorities.stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList())
                .claim("sessionId", sessionId.toString())
                .setIssuedAt(new Date(now))
                .setExpiration(expirationDate)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        log.debug("Token generated, expires at: {}", expirationDate);
        return token;
    }

    public String getUserIdFromToken(String token) throws JwtException {
        return parseClaims(token).getSubject();
    }

    public String extractSessionIdFromToken(String token) throws JwtException {
        Object sessionId = parseClaims(token).get("sessionId");
        if (sessionId == null) {
            throw new JwtException("Session ID not found in token");
        }
        return sessionId.toString();
    }


    public boolean isTokenValid(String token) throws ExpiredJwtException, MalformedJwtException, JwtException, IllegalArgumentException {
        Claims claims = parseClaims(token);

        // Check basic validity
        if (claims.getSubject() == null) {
            return false;
        }

        // Check expiration
        if (isTokenExpired(token)) {
            return false;
        }

        // Check blacklist
        if (isBlacklisted(token)) {
            log.debug("Token is blacklisted");
            return false;
        }

        return true;
    }

    public boolean isTokenExpired(String token) {
        try {
            Date expiration = parseClaims(token).getExpiration();
            return expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        } catch (JwtException e) {
            log.warn("Error checking token expiration: {}", e.getMessage());
            return true;
        }
    }

    public void blacklistToken(String token) {
        try {
            Date expiration = parseClaims(token).getExpiration();
            blacklistService.addToBlacklist(token, expiration);
            log.debug("Token blacklisted, expires at: {}", expiration);
        } catch (JwtException e) {
            log.warn("Failed to blacklist token: {}", e.getMessage());
            throw new IllegalArgumentException("Invalid token", e);
        }
    }

    public boolean isBlacklisted(String token) {
        return blacklistService.isBlacklisted(token);
    }

    public Claims parseClaims(String token) throws JwtException {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public long getTokenExpirationTime(String token) {
        try {
            Date expiration = parseClaims(token).getExpiration();
            return Math.max(0, expiration.getTime() - System.currentTimeMillis());
        } catch (JwtException e) {
            log.debug("Error getting token expiration time: {}", e.getMessage());
            return 0;
        }
    }

    public String getTitleFromToken(String token) throws JwtException {
        return parseClaims(token).get("title", String.class);
    }


    @SuppressWarnings("unchecked")
    public Collection<String> getRolesFromToken(String token) throws JwtException {
        return parseClaims(token).get("roles", Collection.class);
    }
}