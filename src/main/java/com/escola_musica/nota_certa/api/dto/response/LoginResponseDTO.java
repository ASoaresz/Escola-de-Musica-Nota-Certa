package com.escola_musica.nota_certa.api.dto.response;

import java.time.LocalDateTime;

public record LoginResponseDTO(
        String accessToken,
        String tokenType,
        LocalDateTime expiresAt,
        Long id,
        String nome,
        String email
) {
}