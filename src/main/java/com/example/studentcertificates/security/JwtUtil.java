package com.example.studentcertificates.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.security.core.userdetails.UserDetails;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    private final SecretKey secretKey;
    private final long jwtExpirationMs;

    public JwtUtil(@Value("${jwt.secret:change_me_to_secure_secret}") String secret,
                   @Value("${jwt.expiration:3600000}") long jwtExpirationMs) {
        // Attempt to create a secure SecretKey from configured property.
        // Accept raw bytes, base64 or hex strings. If provided secret is too short,
        // fall back to generating a secure random key (development convenience).
        SecretKey key = null;
        try {
            byte[] keyBytes = null;
            if (secret != null) {
                // try base64 first
                try {
                    keyBytes = Base64.getDecoder().decode(secret);
                } catch (IllegalArgumentException ignored) {
                    // not base64, try hex or raw bytes
                    if (secret.matches("^[0-9a-fA-F]+$") && secret.length() % 2 == 0) {
                        keyBytes = hexStringToByteArray(secret);
                    } else {
                        keyBytes = secret.getBytes(StandardCharsets.UTF_8);
                    }
                }
            }

            if (keyBytes != null && keyBytes.length >= 32) {
                key = Keys.hmacShaKeyFor(keyBytes);
            } else {
                log.warn("Configured JWT secret is too short ({} bytes). Generating a random key for development. Set a stronger jwt.secret for production.",
                        keyBytes == null ? 0 : keyBytes.length);
                key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
            }
        } catch (Exception ex) {
            log.error("Failed to initialize JWT secret key, generating random key as fallback", ex);
            key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        }

        this.secretKey = key;
        this.jwtExpirationMs = jwtExpirationMs;
    }

    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }

    public String generateToken(UserDetails userDetails) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtExpirationMs);
        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    public boolean isTokenExpired(String token) {
        Date exp = getClaims(token).getExpiration();
        return exp.before(new Date());
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private Claims getClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token).getBody();
    }

    public long getJwtExpirationMs() {
        return jwtExpirationMs;
    }
}
