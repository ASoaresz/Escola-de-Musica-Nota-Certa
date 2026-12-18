package com.escola_musica.nota_certa.service;

import com.escola_musica.nota_certa.api.exception.EmailJaCadastradoException;
import com.escola_musica.nota_certa.api.exception.SenhaAtualIncorretaException;
import com.escola_musica.nota_certa.entity.Usuario;
import com.escola_musica.nota_certa.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public Usuario cadastrar(String nome, String email, String senha) {

        String nomeNormalizado = nome.trim();

        if (nomeNormalizado.length() < 3 || nomeNormalizado.length() > 120) {
            throw new IllegalArgumentException(
                    "O nome deve possuir entre 3 e 120 caracteres"
            );
        }

        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);

        if (usuarioRepository.existeEmailNormalizado(emailNormalizado)) {
            throw new EmailJaCadastradoException(
                    "Já existe um usuário cadastrado com o e-mail: " + emailNormalizado
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNome(nomeNormalizado);
        usuario.setEmail(emailNormalizado);
        usuario.setSenha(passwordEncoder.encode(senha));
        usuario.setDataCadastro(LocalDateTime.now());
        usuario.setAtivo(true);

        return usuarioRepository.save(usuario);
    }


    public void alterarSenha(Usuario usuario, String senhaAtual, String novaSenha) {

        if (!passwordEncoder.matches(senhaAtual, usuario.getSenha())) {
            throw new SenhaAtualIncorretaException(
                    "A senha atual está incorreta"
            );
        }

        if (passwordEncoder.matches(novaSenha, usuario.getSenha())) {
            throw new IllegalArgumentException(
                    "A nova senha não pode ser igual à senha atual"
            );
        }

        usuario.setSenha(passwordEncoder.encode(novaSenha));

        usuarioRepository.save(usuario);
    }

}