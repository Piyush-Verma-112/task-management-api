package com.taskmanager.restapi.security;

import java.security.Key;
import java.util.Date;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    // Secret key — production mein application.properties mein rakho
    private static final String SECRET = "taskmanager-super-secret-key-minimum-256-bits-long!!";
    private static final long EXPIRY_MS = 24 * 60 * 60 * 1000; // 24 hours

    private final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

    // Token banao — username aur role daalo
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRY_MS))
                .signWith(key)
                .compact();
    }

    // Token se username nikalo
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    // Token se role nikalo
    public String extractRole(String token) {
        return parseClaims(token).get("role", String.class);
    }

    // Token valid hai ya nahi
    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(SECRET.getBytes()))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}