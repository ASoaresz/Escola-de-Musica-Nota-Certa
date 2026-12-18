
package com.escola_musica.nota_certa.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroUsuarioRequestDTO(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 3, max = 120, message = "O nome deve conter entre 3 e 120 caracteres.")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "Informe um endereço de e-mail válido.")
        @Size(max = 250, message = "O e-mail deve ter no máximo 250 caracteres.")
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        @Size(min = 8, message = "A senha deve possuir pelo menos 8 caracteres.")
        @Pattern(
                regexp = "^(?=.*\\p{L})(?=.*\\d).+$",
                message = "A senha deve conter pelo menos uma letra e um número."
        )
        String senha

) {
        public RegistroUsuarioRequestDTO {
                nome = nome == null ? null : nome.trim();
                email = email == null ? null : email.trim();
        }
}