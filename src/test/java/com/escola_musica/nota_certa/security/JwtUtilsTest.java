package com.escola_musica.nota_certa.security;

import com.escola_musica.nota_certa.entity.Usuario;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {

    private static final String ISSUER = "nota-certa-api";

    private byte[] secretBytes;
    private String secret;
    private JwtUtils jwtUtils;
    private JwtUserDetails userDetails;

    @BeforeEach
    void setUp() {
        secretBytes = new byte[32];
        Arrays.fill(secretBytes, (byte) 1);

        secret = Base64.getEncoder().encodeToString(secretBytes);
        jwtUtils = new JwtUtils(secret, 7200000);

        Usuario usuario = new Usuario();
        usuario.setEmail("teste@notacerta.com");
        usuario.setSenha("senha");
        usuario.setAtivo(true);

        userDetails = new JwtUserDetails(usuario);
    }

    @Test
    void deveGerarTokenComDadosDoUsuario() {
        JwtToken jwtToken = jwtUtils.gerarToken(userDetails);

        assertNotNull(jwtToken.accessToken());
        assertEquals("Bearer", jwtToken.tokenType());
        assertNotNull(jwtToken.expiresAt());
        assertEquals(
                "teste@notacerta.com",
                jwtUtils.validarTokenEObterEmail(jwtToken.accessToken())
        );
    }

    @Test
    void deveRejeitarTokenInvalido() {
        assertThrows(
                JwtException.class,
                () -> jwtUtils.validarTokenEObterEmail("token-invalido")
        );
    }

    @Test
    void deveRejeitarTokenExpirado() {
        String tokenExpirado = Jwts.builder()
                .issuer(ISSUER)
                .subject("teste@notacerta.com")
                .issuedAt(new Date(System.currentTimeMillis() - 10000))
                .expiration(new Date(System.currentTimeMillis() - 5000))
                .signWith(Keys.hmacShaKeyFor(secretBytes))
                .compact();

        assertThrows(
                JwtException.class,
                () -> jwtUtils.validarTokenEObterEmail(tokenExpirado)
        );
    }

    @Test
    void deveRejeitarTokenComAssinaturaDeOutraChave() {
        byte[] outraChave = new byte[32];
        Arrays.fill(outraChave, (byte) 2);

        String token = Jwts.builder()
                .issuer(ISSUER)
                .subject("teste@notacerta.com")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(Keys.hmacShaKeyFor(outraChave))
                .compact();

        assertThrows(
                JwtException.class,
                () -> jwtUtils.validarTokenEObterEmail(token)
        );
    }

    @Test
    void deveRejeitarTokenComEmissorInvalido() {
        String token = Jwts.builder()
                .issuer("outro-emissor")
                .subject("teste@notacerta.com")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(Keys.hmacShaKeyFor(secretBytes))
                .compact();

        assertThrows(
                JwtException.class,
                () -> jwtUtils.validarTokenEObterEmail(token)
        );
    }
}