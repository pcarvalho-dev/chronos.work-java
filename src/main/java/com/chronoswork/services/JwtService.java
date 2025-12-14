package com.chronoswork.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtService {
    
    @Value("${jwt.access.secret}")
    private String accessSecret;
    
    @Value("${jwt.refresh.secret}")
    private String refreshSecret;
    
    @Value("${jwt.access.expiration}")
    private Long accessExpiration;
    
    @Value("${jwt.refresh.expiration}")
    private Long refreshExpiration;
    
    private SecretKey getAccessSecretKey() {
        return Keys.hmacShaKeyFor(accessSecret.getBytes(StandardCharsets.UTF_8));
    }
    
    private SecretKey getRefreshSecretKey() {
        return Keys.hmacShaKeyFor(refreshSecret.getBytes(StandardCharsets.UTF_8));
    }
    
    public String generateAccessToken(Long userId, String email) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("email", email);
        
        return Jwts.builder()
                .claims(claims)
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessExpiration))
                .signWith(getAccessSecretKey())
                .compact();
    }
    
    public String generateRefreshToken(Long userId, String email) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("email", email);
        
        return Jwts.builder()
                .claims(claims)
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshExpiration))
                .signWith(getRefreshSecretKey())
                .compact();
    }
    
    public TokenPair generateTokens(Long userId, String email) {
        return new TokenPair(
            generateAccessToken(userId, email),
            generateRefreshToken(userId, email)
        );
    }
    
    public Claims verifyAccessToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getAccessSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            throw new RuntimeException("Invalid or expired access token", e);
        }
    }
    
    public Claims verifyRefreshToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getRefreshSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            throw new RuntimeException("Invalid or expired refresh token", e);
        }
    }
    
    public Long getUserIdFromToken(Claims claims) {
        return Long.valueOf(claims.get("userId").toString());
    }
    
    public String getEmailFromToken(Claims claims) {
        return claims.get("email", String.class);
    }
    
    public static class TokenPair {
        private final String accessToken;
        private final String refreshToken;
        
        public TokenPair(String accessToken, String refreshToken) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
        }
        
        public String getAccessToken() {
            return accessToken;
        }
        
        public String getRefreshToken() {
            return refreshToken;
        }
    }
}
