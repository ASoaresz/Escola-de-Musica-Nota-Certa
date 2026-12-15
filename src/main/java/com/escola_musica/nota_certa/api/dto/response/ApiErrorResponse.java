package com.escola_musica.nota_certa.api.dto.response;

public record ApiErrorResponse(
        int status,
        String erro,
        String mensagem
) {
}
