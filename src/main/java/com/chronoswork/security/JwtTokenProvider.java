package com.chronoswork.security;

import com.chronoswork.services.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {
    
    private final JwtService jwtService;
    
    public JwtTokenProvider(JwtService jwtService) {
        this.jwtService = jwtService;
    }
    
    public Claims validateToken(String token) {
        return jwtService.verifyAccessToken(token);
    }
    
    public Long getUserIdFromToken(Claims claims) {
        return jwtService.getUserIdFromToken(claims);
    }
    
    public String getEmailFromToken(Claims claims) {
        return jwtService.getEmailFromToken(claims);
    }
}
