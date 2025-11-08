package com.jamlech.shop.AuthModule.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Date;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class JwtService {
    private final KeyUtils keyUtils;
    private final SecurityUtils securityUtils;
    private PrivateKey privateKey;
    private PublicKey publicKey;
    @Value("${security.jwt.access-token-expiration}")
    private long accessTokenExpiration;
    @Value("${security.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;


    @PostConstruct
    public void init() throws Exception {
        this.privateKey = keyUtils.loadPrivateKey("keys/private-secret.pem");
        this.publicKey = keyUtils.loadPublicKey("keys/public-secret.pem");
    }

    public String generateAccessToken(String username) {
        Map<String, Object> claims = Map.of(
                securityUtils.TOKEN_TYPE, "ACCESS_TOKEN");
        return buildToken(claims, username, this.accessTokenExpiration);
    }

    public String generateRefreshToken(String username) {
        Map<String, Object> claims = Map.of(
                securityUtils.TOKEN_TYPE, "REFRESH_TOKEN");
        return buildToken(claims, username, this.refreshTokenExpiration);
    }

    public boolean isTokenValid(String token, String expectedUsername) {
        String username = extractUsername(token);
        return (username.equals(expectedUsername) && !isTokenExpired(token));
    }

    public String refreshAccessToken(String refreshToken) {
        Claims claims = extractClaims(refreshToken);
        if (!"REFRESH_TOKEN".equals(claims.get(securityUtils.TOKEN_TYPE))) {
            throw new JwtException("Invalid Token type");
        }
        if (isTokenExpired(refreshToken)) {
            throw new JwtException("Token has expired");
        }
        String username = claims.getSubject();
        return generateAccessToken(username);
    }


    private String buildToken(Map<String, Object> claims, String username, long expiration) {
        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(this.privateKey)
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    private Claims extractClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(this.publicKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException e) {
            throw new JwtException("Invalid Jwt token:", e);
        }
    }

    private boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }


}
