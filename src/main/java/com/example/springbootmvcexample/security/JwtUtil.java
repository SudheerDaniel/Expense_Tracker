package com.example.springbootmvcexample.security;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;
import java.util.UUID;


@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    private Key getSigningKey() {
        // builds a fixed signing key from the configured secret, instead of generating a random one on every restart
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
 
    // generated a short-lived access token (15 minutes) used for normal API requests
    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .claim("type", "access")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
                .signWith(getSigningKey())
                .compact();
    }

    // generate a long-lived refresh token (7 days) used to obtain new access tokens without re-login
    // jti (random UUID) makes every refresh token unique, even when two are issued in the same second for the same user
    public String generateRefreshToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setId(UUID.randomUUID().toString())
                .claim("type", "refresh")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                .signWith(getSigningKey())
                .compact();
    }

    public Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
        
    }
    public String extractEmail(String token) {
        return getClaims(token).getSubject();
    }

    public boolean isAccessToken(String token) {
        return hasType(token, "access");
    }

    public boolean isRefreshToken(String token) {
        return hasType(token, "refresh");
    }

    public boolean hasType(String token, String expected) {
        try {
            return expected.equals(getClaims(token).get("type", String.class));
        } catch (Exception e) {
            return false;
        }
    }

}
