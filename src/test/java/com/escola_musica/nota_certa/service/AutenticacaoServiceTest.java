package com.escola_musica.nota_certa.service;

import com.escola_musica.nota_certa.api.dto.response.LoginResponseDTO;
import com.escola_musica.nota_certa.entity.Usuario;
import com.escola_musica.nota_certa.security.JwtToken;
import com.escola_musica.nota_certa.security.JwtUserDetails;
import com.escola_musica.nota_certa.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutenticacaoServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AutenticacaoService autenticacaoService;

    private JwtUserDetails userDetails;
    private JwtToken jwtToken;

    @BeforeEach
    void setUp() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Usuário Teste");
        usuario.setEmail("teste@notacerta.com");
        usuario.setSenha("senha-criptografada");
        usuario.setAtivo(true);

        userDetails = new JwtUserDetails(usuario);

        jwtToken = new JwtToken(
                "token-gerado",
                "Bearer",
                LocalDateTime.now().plusHours(2)
        );
    }

    @Test
    void deveAutenticarUsuarioComSucesso() {
        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(jwtUtils.gerarToken(userDetails)).thenReturn(jwtToken);

        LoginResponseDTO resposta = autenticacaoService.autenticar(
                "TESTE@NOTACERTA.COM",
                "senha123"
        );

        assertEquals("token-gerado", resposta.accessToken());
        assertEquals("Bearer", resposta.tokenType());
        assertEquals(1L, resposta.id());
        assertEquals("Usuário Teste", resposta.nome());
        assertEquals("teste@notacerta.com", resposta.email());

        verify(jwtUtils).gerarToken(userDetails);
    }

    @Test
    void deveFalharQuandoCredenciaisForemInvalidas() {
        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenThrow(new BadCredentialsException("Credenciais inválidas"));

        assertThrows(
                BadCredentialsException.class,
                () -> autenticacaoService.autenticar(
                        "teste@notacerta.com",
                        "senha-incorreta"
                )
        );

        verify(jwtUtils, never()).gerarToken(any());
    }

    @Test
    void deveFalharQuandoUsuarioEstiverInativo() {
        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenThrow(new DisabledException("Usuário inativo"));

        assertThrows(
                DisabledException.class,
                () -> autenticacaoService.autenticar(
                        "teste@notacerta.com",
                        "senha123"
                )
        );

        verify(jwtUtils, never()).gerarToken(any());
    }
}
