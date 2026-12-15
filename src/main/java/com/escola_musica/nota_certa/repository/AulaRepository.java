package com.escola_musica.nota_certa.repository;

import com.escola_musica.nota_certa.entity.Aula;
import com.escola_musica.nota_certa.enums.StatusAula;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AulaRepository extends
        JpaRepository<Aula, Long>,
        JpaSpecificationExecutor<Aula> {

    @Override
    @EntityGraph(attributePaths = {"aluno", "curso"})
    Optional<Aula> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"aluno", "curso"})
    Page<Aula> findAll(Specification<Aula> spec, Pageable pageable);

    boolean existsByAlunoIdAndDataHoraAndStatus(
            Long alunoId,
            LocalDateTime dataHora,
            StatusAula status
    );
}