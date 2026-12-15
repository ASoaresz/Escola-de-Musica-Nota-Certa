package com.escola_musica.nota_certa.api.dto.response;

import java.util.Map;

public record ApiValidationErrorResponse(
        int status,
        String erro,
        String mensagem,
        Map<String, String> erros
) {
}
