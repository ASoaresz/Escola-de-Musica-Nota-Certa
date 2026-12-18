package com.escola_musica.nota_certa.api.controller;

import com.escola_musica.nota_certa.api.dto.request.AlterarSenhaRequestDTO;
import com.escola_musica.nota_certa.api.dto.request.LoginRequestDTO;
import com.escola_musica.nota_certa.api.dto.request.RegistroUsuarioRequestDTO;
import com.escola_musica.nota_certa.api.dto.response.LoginResponseDTO;
import com.escola_musica.nota_certa.api.dto.response.MensagemResponseDTO;
import com.escola_musica.nota_certa.api.dto.response.UsuarioResponseDTO;
import com.escola_musica.nota_certa.entity.Usuario;
import com.escola_musica.nota_certa.security.JwtUserDetails;
import com.escola_musica.nota_certa.service.AutenticacaoService;
import com.escola_musica.nota_certa.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final AutenticacaoService autenticacaoService;

    public AuthController(
            UsuarioService usuarioService,
            AutenticacaoService autenticacaoService
    ) {
        this.usuarioService = usuarioService;
        this.autenticacaoService = autenticacaoService;
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponseDTO> registrar(
            @Valid @RequestBody RegistroUsuarioRequestDTO request
    ) {
        Usuario usuario = usuarioService.cadastrar(
                request.nome(),
                request.email(),
                request.senha()
        );

        UsuarioResponseDTO resposta = new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getDataCadastro(),
                usuario.isAtivo()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request
    ) {
        return ResponseEntity.ok(
                autenticacaoService.autenticar(
                        request.email(),
                        request.senha()
                )
        );
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> obterUsuarioAutenticado(
            @AuthenticationPrincipal JwtUserDetails userDetails
    ) {
        Usuario usuario = userDetails.getUsuario();

        UsuarioResponseDTO resposta = new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getDataCadastro(),
                usuario.isAtivo()
        );

        return ResponseEntity.ok(resposta);
    }

    @PatchMapping("/senha")
    public ResponseEntity<MensagemResponseDTO> alterarSenha(
            @AuthenticationPrincipal JwtUserDetails userDetails,
            @Valid @RequestBody AlterarSenhaRequestDTO request
    ) {
        usuarioService.alterarSenha(
                userDetails.getUsuario(),
                request.senhaAtual(),
                request.novaSenha()
        );

        return ResponseEntity.ok(
                new MensagemResponseDTO("Senha alterada com sucesso.")
        );
    }
}