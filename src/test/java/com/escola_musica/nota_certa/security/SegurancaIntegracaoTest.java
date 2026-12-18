package com.escola_musica.nota_certa.security;

import com.escola_musica.nota_certa.entity.Usuario;
import com.escola_musica.nota_certa.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SegurancaIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String tokenValido;

    @BeforeEach
    void configurarUsuario() {
        Usuario usuario = new Usuario();
        usuario.setNome("Usuario Teste");
        usuario.setEmail("integracao@nota-certa.com");
        usuario.setSenha(passwordEncoder.encode("SenhaTeste123"));
        usuario.setDataCadastro(LocalDateTime.now());
        usuario.setAtivo(true);

        usuario = usuarioRepository.save(usuario);

        JwtUserDetails userDetails = new JwtUserDetails(usuario);
        tokenValido = jwtUtils.gerarToken(userDetails).accessToken();
    }

    @Test
    void deveRetornar401QuandoAcessarAlunosSemToken() throws Exception {
        mockMvc.perform(get("/alunos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar401QuandoAcessarAlunosComTokenInvalido() throws Exception {
        mockMvc.perform(get("/alunos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-invalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar200QuandoAcessarAlunosComTokenValido() throws Exception {
        mockMvc.perform(get("/alunos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenValido))
                .andExpect(status().isOk());
    }

    @Test
    void deveRetornar401QuandoAcessarAlunoPorIdSemToken() throws Exception {
        mockMvc.perform(get("/alunos/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar401QuandoAcessarCursosSemToken() throws Exception {
        mockMvc.perform(get("/cursos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar401QuandoAcessarAulasSemToken() throws Exception {
        mockMvc.perform(get("/aulas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRegistrarUsuarioComDadosValidos() throws Exception {
        String json = """
                {
                    "nome": "Novo Usuario",
                    "email": "novo.usuario@nota-certa.com",
                    "senha": "SenhaTeste123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void deveRetornar409QuandoRegistrarEmailJaCadastrado() throws Exception {
        String json = """
                {
                    "nome": "Usuario Existente",
                    "email": "integracao@nota-certa.com",
                    "senha": "SenhaTeste123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict());
    }

    @Test
    void deveRetornar400QuandoRegistrarDadosInvalidos() throws Exception {
        String json = """
                {
                    "nome": "AB",
                    "email": "email-invalido",
                    "senha": "123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRealizarLoginComCredenciaisValidas() throws Exception {
        String json = """
                {
                    "email": "integracao@nota-certa.com",
                    "senha": "SenhaTeste123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    void deveRetornar401QuandoLoginComSenhaIncorreta() throws Exception {
        String json = """
                {
                    "email": "integracao@nota-certa.com",
                    "senha": "SenhaErrada123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar401QuandoLoginComEmailInexistente() throws Exception {
        String json = """
                {
                    "email": "inexistente@nota-certa.com",
                    "senha": "SenhaTeste123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar401QuandoLoginComUsuarioInativo() throws Exception {
        Usuario usuarioInativo = new Usuario();
        usuarioInativo.setNome("Usuario Inativo");
        usuarioInativo.setEmail("inativo@nota-certa.com");
        usuarioInativo.setSenha(passwordEncoder.encode("SenhaTeste123"));
        usuarioInativo.setDataCadastro(LocalDateTime.now());
        usuarioInativo.setAtivo(false);

        usuarioRepository.save(usuarioInativo);

        String json = """
                {
                    "email": "inativo@nota-certa.com",
                    "senha": "SenhaTeste123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveConsultarUsuarioAutenticado() throws Exception {
        mockMvc.perform(get("/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenValido))
                .andExpect(status().isOk());
    }

    @Test
    void deveRetornar401AoConsultarUsuarioSemToken() throws Exception {
        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveAlterarSenhaComSenhaAtualCorreta() throws Exception {
        String json = """
                {
                    "senhaAtual": "SenhaTeste123",
                    "novaSenha": "NovaSenha123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.patch("/auth/senha")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenValido)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    void deveRetornar400QuandoAlterarSenhaComSenhaAtualIncorreta() throws Exception {
        String json = """
                {
                    "senhaAtual": "SenhaErrada123",
                    "novaSenha": "NovaSenha123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.patch("/auth/senha")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenValido)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar400QuandoNovaSenhaForIgualASenhaAtual() throws Exception {
        String json = """
                {
                    "senhaAtual": "SenhaTeste123",
                    "novaSenha": "SenhaTeste123"
                }
                """;

        mockMvc.perform(MockMvcRequestBuilders.patch("/auth/senha")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenValido)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar401QuandoUsuarioForDesativadoAposGerarToken() throws Exception {
        Usuario usuario = usuarioRepository.buscarPorEmailNormalizado("integracao@nota-certa.com")
                .orElseThrow();

        usuario.setAtivo(false);
        usuarioRepository.saveAndFlush(usuario);

        mockMvc.perform(get("/alunos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenValido))
                .andExpect(status().isUnauthorized());
    }
}