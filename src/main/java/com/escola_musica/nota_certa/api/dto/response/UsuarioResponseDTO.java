package com.escola_musica.nota_certa.api.dto.response;

import java.time.LocalDateTime;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        LocalDateTime dataCadastro,
        boolean ativo
) {
}