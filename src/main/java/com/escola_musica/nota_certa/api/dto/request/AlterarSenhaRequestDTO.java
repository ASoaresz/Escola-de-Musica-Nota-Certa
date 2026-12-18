package com.escola_musica.nota_certa.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AlterarSenhaRequestDTO(

        @NotBlank(message = "A senha atual é obrigatória")
        String senhaAtual,

        @NotBlank(message = "A nova senha é obrigatória")
        @Size(min = 8, message = "A nova senha deve ter no mínimo 8 caracteres")
        @Pattern(
                regexp = "^(?=.*\\p{L})(?=.*\\d).+$",
                message = "A nova senha deve conter pelo menos uma letra e um número"
        )
        String novaSenha
) {
}
