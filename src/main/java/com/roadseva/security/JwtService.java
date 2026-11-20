
package com.roadseva.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final SecretKey secretKey;

    private final long expirationTime = 86400000; // 24 hours

    public JwtService() {

        String secret = System.getenv("ROADSEVA_JWT_SECRET");

        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException(
                "Set ROADSEVA_JWT_SECRET environment variable (minimum 32 characters)"
            );
        }

        this.secretKey = Keys.hmacShaKeyFor(
            secret.getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );
    }

    public String generateToken(String email) {

        Date now = new Date();

        return Jwts.builder()
            .subject(email)
            .issuedAt(now)
            .expiration(new Date(now.getTime() + expirationTime))
            .signWith(secretKey)
            .compact();
    }

    public String extractEmail(String token) {

        return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
    }

    public boolean isTokenValid(String token, String email) {

        try {
            return extractEmail(token).equals(email);
        } catch (Exception exception) {
            return false;
        }
    }
}
