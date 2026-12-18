package com.escola_musica.nota_certa.repository;

import com.escola_musica.nota_certa.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @Query("""
            SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END
            FROM Usuario u
            WHERE LOWER(TRIM(u.email)) = LOWER(TRIM(:email))
            """)
    boolean existeEmailNormalizado(@Param("email") String email);

    @Query("""
            SELECT u
            FROM Usuario u
            WHERE LOWER(TRIM(u.email)) = LOWER(TRIM(:email))
            """)
    Optional<Usuario> buscarPorEmailNormalizado(@Param("email") String email);
}