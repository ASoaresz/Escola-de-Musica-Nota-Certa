package com.escola_musica.nota_certa.service;

import com.escola_musica.nota_certa.api.dto.response.LoginResponseDTO;
import com.escola_musica.nota_certa.entity.Usuario;
import com.escola_musica.nota_certa.security.JwtToken;
import com.escola_musica.nota_certa.security.JwtUserDetails;
import com.escola_musica.nota_certa.security.JwtUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AutenticacaoService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public AutenticacaoService(
            AuthenticationManager authenticationManager,
            JwtUtils jwtUtils
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }

    public LoginResponseDTO autenticar(String email, String senha) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email.trim().toLowerCase(Locale.ROOT),
                        senha
                )
        );

        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();

        Usuario usuario = userDetails.getUsuario();

        JwtToken jwtToken = jwtUtils.gerarToken(userDetails);

        return new LoginResponseDTO(
                jwtToken.accessToken(),
                jwtToken.tokenType(),
                jwtToken.expiresAt(),
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail()
        );
    }
}