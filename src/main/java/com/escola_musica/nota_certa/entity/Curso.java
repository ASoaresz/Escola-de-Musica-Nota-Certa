package com.escola_musica.nota_certa.entity;

import com.escola_musica.nota_certa.enums.Instrumento;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "cursos")
@Getter
@Setter
public class Curso extends EntidadeBase {

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(name = "nome_curso", nullable = false, length = 120)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Instrumento instrumento;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precoPadrao;

    @Column(nullable = false)
    private Boolean ativo;

    @PrePersist
    public void prePersist() {
        if (this.ativo == null) {
            this.ativo = true;
        }
    }
}