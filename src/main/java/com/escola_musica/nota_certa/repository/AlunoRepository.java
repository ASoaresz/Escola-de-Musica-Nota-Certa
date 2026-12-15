package com.escola_musica.nota_certa.repository;

import com.escola_musica.nota_certa.entity.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AlunoRepository extends
        JpaRepository<Aluno, Long>,
        JpaSpecificationExecutor<Aluno> {

    @Query("""
            SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END
            FROM Aluno a
            WHERE LOWER(TRIM(a.email)) = LOWER(TRIM(:email))
            """)
    boolean existeEmailNormalizado(@Param("email") String email);

    @Query("""
            SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END
            FROM Aluno a
            WHERE LOWER(TRIM(a.email)) = LOWER(TRIM(:email))
            AND a.id <> :id
            """)
    boolean existeEmailNormalizadoParaOutroAluno(
            @Param("email") String email,
            @Param("id") Long id
    );
}
