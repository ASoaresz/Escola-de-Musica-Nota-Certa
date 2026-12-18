package com.escola_musica.nota_certa.api.exception;

public class SenhaAtualIncorretaException extends RuntimeException {

    public SenhaAtualIncorretaException(String message) {
        super(message);
    }
}