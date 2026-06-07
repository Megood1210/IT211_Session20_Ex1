package com.bai1.util;

import com.bai1.exception.InvalidTokenException;
import com.bai1.exception.TokenExpiredException;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-expiration}")
    private long accessExpiration;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateAccessToken(UserDetails userDetails) {
        List<String> roles = userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                        .toList();

        return Jwts.builder().subject(userDetails.getUsername()).claim("roles", roles)
                .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + accessExpiration))
                .signWith(getSigningKey()).compact();
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return Jwts.builder().subject(userDetails.getUsername()).issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshExpiration))
                .signWith(getSigningKey()).compact();
    }

    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    public Claims extractClaims(String token) {
        try {
            return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();

        } catch (ExpiredJwtException e) {
            throw new TokenExpiredException("Access token expired");
        } catch (MalformedJwtException | SecurityException | UnsupportedJwtException |
                 IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid JWT signature");
        }
    }

    public boolean isTokenValid(String token) {
        try {
            extractClaims(token);
            return true;

        } catch (Exception e) {
            return false;
        }
    }
}