package com.beko.DemoBank_v1.helpers.authorization;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;

@Service
public class JwtService {

    @Value("${demoBank.app.secret:local-dev-secret-key-change-in-production-minimum-32-bytes}")
    private String appSecret;

    @Value("${demoBank.app.expires.in:604800000}")
    private long expiresIn;

    private Key getSigningKey() {
        byte[] keyBytes = appSecret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            try {
                keyBytes = MessageDigest.getInstance("SHA-256").digest(keyBytes);
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("SHA-256 not available", e);
            }
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(String userEmail) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiresIn);

        return Jwts.builder()
                .setSubject(userEmail)
                .setIssuedAt(now)
                .setExpiration(expirationDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims decodeToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        try {
            Jws<Claims> claimsJws = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return claimsJws.getBody();
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isTokenIncluded(String req) {
        return req != null && !req.trim().isEmpty();
    }

    public String getAccessTokenFromHeader(String req) {
        if (req == null) {
            return null;
        }
        String[] parts = req.trim().split("\\s+");
        if (parts.length < 2) {
            return null;
        }
        return parts[1].trim();
    }
}
