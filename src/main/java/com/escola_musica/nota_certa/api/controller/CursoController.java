package com.escola_musica.nota_certa.api.controller;

import com.escola_musica.nota_certa.api.dto.filter.CursoFilterDTO;
import com.escola_musica.nota_certa.api.dto.request.CursoRequestDTO;
import com.escola_musica.nota_certa.api.dto.response.CursoResponseDTO;
import com.escola_musica.nota_certa.api.validation.AtualizarCurso;
import com.escola_musica.nota_certa.enums.Instrumento;
import com.escola_musica.nota_certa.service.CursoService;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cursos")
public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @GetMapping
    public ResponseEntity<Page<CursoResponseDTO>> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Instrumento instrumento,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        CursoFilterDTO filtro = new CursoFilterDTO(nome, instrumento);

        return ResponseEntity.ok(cursoService.listarComFiltros(filtro, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CursoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(cursoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<CursoResponseDTO> salvar(
            @Valid @RequestBody CursoRequestDTO dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cursoService.salvar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CursoResponseDTO> atualizar(
            @PathVariable Long id,
            @Validated({Default.class, AtualizarCurso.class})
            @RequestBody CursoRequestDTO dto
    ) {
        return ResponseEntity.ok(cursoService.atualizar(id, dto));
    }
}
