package com.sujith.meetmind.common.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private final String jwtSecret;
    private final long expiration;

    public JwtService(
            @Value("${jwt.secret}") String jwtSecret,
            @Value("${jwt.expiration}") long expiration){
        this.jwtSecret = jwtSecret;
        this.expiration = expiration;
    }

    private SecretKey getSigningKey(){
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String email){
        Date issuedAt = new Date();
        Date expiredAt = new Date(issuedAt.getTime() + expiration);

        return Jwts.builder()
                .subject(email)
                .issuedAt(issuedAt)
                .expiration(expiredAt)
                .signWith(getSigningKey())
                .compact();
    }

    public String extractEmail(String token){
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean validateToken(String token,String email){
        try{
            String extractedEmail=extractEmail(token);
            return extractedEmail.equals(email);
        }
        catch (JwtException | IllegalArgumentException ex){
            return false;
        }
    }
}
