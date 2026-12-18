package com.escola_musica.nota_certa.service;

import com.escola_musica.nota_certa.api.exception.EmailJaCadastradoException;
import com.escola_musica.nota_certa.api.exception.SenhaAtualIncorretaException;
import com.escola_musica.nota_certa.entity.Usuario;
import com.escola_musica.nota_certa.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void deveCadastrarUsuarioComSucesso() {

        when(usuarioRepository.existeEmailNormalizado("joao@email.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Senha123"))
                .thenReturn("senhaCriptografada");

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> {
                    Usuario usuario = invocation.getArgument(0);
                    usuario.setId(1L);
                    return usuario;
                });

        Usuario resposta = usuarioService.cadastrar(
                "João Silva",
                "joao@email.com",
                "Senha123"
        );

        assertNotNull(resposta);
        assertEquals(1L, resposta.getId());
        assertEquals("João Silva", resposta.getNome());
        assertEquals("joao@email.com", resposta.getEmail());
        assertEquals("senhaCriptografada", resposta.getSenha());
        assertNotNull(resposta.getDataCadastro());
        assertTrue(resposta.isAtivo());

        verify(usuarioRepository).existeEmailNormalizado("joao@email.com");
        verify(passwordEncoder).encode("Senha123");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void deveLancarExcecaoQuandoEmailJaEstiverCadastrado() {

        when(usuarioRepository.existeEmailNormalizado("joao@email.com"))
                .thenReturn(true);

        assertThrows(
                EmailJaCadastradoException.class,
                () -> usuarioService.cadastrar(
                        "João Silva",
                        "joao@email.com",
                        "Senha123"
                )
        );

        verify(usuarioRepository).existeEmailNormalizado("joao@email.com");
        verify(passwordEncoder, never()).encode(anyString());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void deveNormalizarEmailAntesDeCadastrarUsuario() {

        when(usuarioRepository.existeEmailNormalizado("joao@email.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Senha123"))
                .thenReturn("senhaCriptografada");

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resposta = usuarioService.cadastrar(
                "João Silva",
                "  JOAO@EMAIL.COM  ",
                "Senha123"
        );

        assertEquals("joao@email.com", resposta.getEmail());

        verify(usuarioRepository).existeEmailNormalizado("joao@email.com");
        verify(usuarioRepository).save(any(Usuario.class));
        }

        @Test
        void deveAlterarSenhaComSucesso() {
            Usuario usuario = new Usuario();
            usuario.setId(1L);
            usuario.setEmail("joao@email.com");
            usuario.setSenha("senhaAntigaCriptografada");

            when(passwordEncoder.matches(
                    "SenhaAntiga123",
                    "senhaAntigaCriptografada"
            )).thenReturn(true);

            when(passwordEncoder.matches(
                    "SenhaNova123",
                    "senhaAntigaCriptografada"
            )).thenReturn(false);

            when(passwordEncoder.encode("SenhaNova123"))
                    .thenReturn("senhaNovaCriptografada");

            usuarioService.alterarSenha(
                    usuario,
                    "SenhaAntiga123",
                    "SenhaNova123"
            );

            assertEquals("senhaNovaCriptografada", usuario.getSenha());

            verify(passwordEncoder).encode("SenhaNova123");
            verify(usuarioRepository).save(usuario);
        }

        @Test
        void deveLancarExcecaoQuandoSenhaAtualEstiverIncorreta() {
            Usuario usuario = new Usuario();
            usuario.setSenha("senhaAntigaCriptografada");

            when(passwordEncoder.matches(
                    "SenhaErrada123",
                    "senhaAntigaCriptografada"
            )).thenReturn(false);

            assertThrows(
                    SenhaAtualIncorretaException.class,
                    () -> usuarioService.alterarSenha(
                            usuario,
                            "SenhaErrada123",
                            "SenhaNova123"
                    )
            );

            verify(passwordEncoder, never()).encode(anyString());
            verify(usuarioRepository, never()).save(any(Usuario.class));
        }

        @Test
        void deveRejeitarNovaSenhaIgualASenhaAtual() {
            Usuario usuario = new Usuario();
            usuario.setSenha("senhaAntigaCriptografada");

            when(passwordEncoder.matches(
                    "SenhaAntiga123",
                    "senhaAntigaCriptografada"
            )).thenReturn(true);

            assertThrows(
                    IllegalArgumentException.class,
                    () -> usuarioService.alterarSenha(
                            usuario,
                            "SenhaAntiga123",
                            "SenhaAntiga123"
                    )
            );

            verify(passwordEncoder, never()).encode(anyString());
            verify(usuarioRepository, never()).save(any(Usuario.class));
    }

}
