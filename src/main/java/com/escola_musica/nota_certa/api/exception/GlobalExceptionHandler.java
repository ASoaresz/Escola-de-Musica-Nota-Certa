package com.escola_musica.nota_certa.api.exception;

import com.escola_musica.nota_certa.api.dto.response.ApiErrorResponse;
import com.escola_musica.nota_certa.api.dto.response.ApiValidationErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ApiErrorResponse> tratarNaoEncontrado(
            RecursoNaoEncontradoException ex
    ) {
        ApiErrorResponse resposta = new ApiErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resposta);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiValidationErrorResponse> tratarValidacao(
            MethodArgumentNotValidException ex
    ) {
        Map<String, String> erros = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(erro ->
                erros.putIfAbsent(
                        erro.getField(),
                        erro.getDefaultMessage()
                )
        );

        ApiValidationErrorResponse resposta = new ApiValidationErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                "Existem campos inválidos",
                erros
        );

        return ResponseEntity.badRequest().body(resposta);
    }

    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<ApiErrorResponse> tratarEmailDuplicado(
            EmailJaCadastradoException ex
    ) {
        ApiErrorResponse resposta = new ApiErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(resposta);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> tratarIntegridadeDados(
            DataIntegrityViolationException ex
    ) {
        ApiErrorResponse resposta = new ApiErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                "Não foi possível concluir a operação devido a uma restrição dos dados informados."
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(resposta);
    }

    @ExceptionHandler(CodigoCursoJaCadastradoException.class)
    public ResponseEntity<ApiErrorResponse> tratarCodigoCursoJaCadastrado(
            CodigoCursoJaCadastradoException ex
    ) {
        ApiErrorResponse resposta = new ApiErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(resposta);
    }

    @ExceptionHandler(AulaConflitoException.class)
    public ResponseEntity<ApiErrorResponse> tratarAulaConflito(
            AulaConflitoException ex
    ) {
        ApiErrorResponse resposta = new ApiErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(resposta);
    }

    @ExceptionHandler(RecursoInativoException.class)
    public ResponseEntity<ApiErrorResponse> tratarRecursoInativo(
            RecursoInativoException ex
    ) {
        ApiErrorResponse resposta = new ApiErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(resposta);
    }

    @ExceptionHandler(StatusAulaInvalidoException.class)
    public ResponseEntity<ApiErrorResponse> tratarStatusAulaInvalido(
            StatusAulaInvalidoException ex
    ) {
        ApiErrorResponse resposta = new ApiErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(resposta);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> tratarCorpoInvalido(
            HttpMessageNotReadableException ex
    ) {
        String mensagem = "O corpo da requisição contém dados inválidos.";

        Throwable causa = ex.getMostSpecificCause();

        if (causa instanceof InvalidFormatException invalid
                && invalid.getTargetType().isEnum()) {

            Class<?> tipoEnum = invalid.getTargetType();

            String valoresPermitidos = Arrays.stream(tipoEnum.getEnumConstants())
                    .map(valor -> ((Enum<?>) valor).name())
                    .collect(Collectors.joining(", "));

            mensagem = "Valor inválido para o campo. Valores permitidos: "
                    + valoresPermitidos;
        }

        ApiErrorResponse resposta = new ApiErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                mensagem
        );

        return ResponseEntity.badRequest().body(resposta);
    }


    @ExceptionHandler(SenhaAtualIncorretaException.class)
    public ResponseEntity<ApiErrorResponse> tratarSenhaAtualIncorreta(
            SenhaAtualIncorretaException ex
    ) {
        ApiErrorResponse resposta = new ApiErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage()
        );

        return ResponseEntity.badRequest().body(resposta);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> tratarCredenciaisInvalidas(
            BadCredentialsException ex
    ) {
        ApiErrorResponse resposta = new ApiErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                "E-mail ou senha inválidos."
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(resposta);
    }


    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> tratarArgumentoInvalido(
            IllegalArgumentException ex
    ) {
        ApiErrorResponse resposta = new ApiErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage()
        );

        return ResponseEntity.badRequest().body(resposta);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> tratarErroInterno(Exception ex) {
        log.error("Erro interno inesperado na aplicação", ex);

        ApiErrorResponse resposta = new ApiErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                "Ocorreu um erro interno inesperado. Tente novamente mais tarde."
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiErrorResponse> tratarUsuarioInativo(
            DisabledException ex
    ) {
        ApiErrorResponse resposta = new ApiErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                "E-mail ou senha inválidos."
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(resposta);
    }
}
