
package com.escola_musica.nota_certa.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Component
public class JwtUtils {

    private static final String ISSUER = "nota-certa-api";

    private final SecretKey secretKey;
    private final long expiration;

    public JwtUtils(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration}") long expiration
    ) {
        if (expiration <= 0) {
            throw new IllegalStateException(
                    "A expiração do JWT deve ser maior que zero"
            );
        }

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "A chave secreta do JWT não foi configurada"
            );
        }

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "A chave secreta do JWT deve possuir pelo menos 256 bits"
            );
        }

        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.expiration = expiration;
    }

    public JwtToken gerarToken(JwtUserDetails userDetails) {

        Instant agora = Instant.now();
        Instant expiracao = agora.plusMillis(expiration);

        String token = Jwts.builder()
                .issuer(ISSUER)
                .subject(userDetails.getUsername())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(expiracao))
                .signWith(secretKey)
                .compact();

        LocalDateTime expiresAt = LocalDateTime.ofInstant(
                expiracao,
                ZoneId.systemDefault()
        );

        return new JwtToken(token, "Bearer", expiresAt);
    }

    public String validarTokenEObterEmail(String token) {

        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .requireIssuer(ISSUER)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String email = claims.getSubject();

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Token JWT sem identificação de usuário");
        }

        return email;
    }
}