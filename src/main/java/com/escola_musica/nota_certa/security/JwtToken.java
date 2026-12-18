package com.escola_musica.nota_certa.security;

import java.time.LocalDateTime;

public record JwtToken(
        String accessToken,
        String tokenType,
        LocalDateTime expiresAt
) {
}