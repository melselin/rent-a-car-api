package com.melselin.rentacar.core.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey key;
    private final Duration lifetime;

    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.lifetime}") Duration lifetime) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.lifetime = lifetime;
    }

    public String createToken(int customerId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(customerId))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(lifetime)))
                .signWith(key)
                .compact();
    }

    /** Empty when the token is broken, expired, or signed by somebody else. */
    public Optional<Integer> readCustomerId(String token) {
        try {
            String subject = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
            return Optional.of(Integer.valueOf(subject));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
