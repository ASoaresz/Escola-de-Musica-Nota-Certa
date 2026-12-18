package com.escola_musica.nota_certa.api.dto.request;

import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginRequestDTO {

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "Informe um endereço de e-mail válido.")
        private String email;

        @NotBlank(message = "A senha é obrigatória.")
        private String senha;

        public String email() {
                return email;
        }

        public String senha() {
                return senha;
        }

        @JsonSetter("email")
        public void setEmail(String email) {
                this.email = email == null ? null : email.trim();
        }

        @JsonSetter("senha")
        public void setSenha(String senha) {
                this.senha = senha;
        }
}