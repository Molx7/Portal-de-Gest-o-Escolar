package com.escola.controller;

import com.escola.dto.AvisoDto;
import com.escola.dto.AvisoLeituraDto;
import com.escola.security.UserPrincipal;
import com.escola.service.AvisoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/avisos")
public class AvisoController {

    private final AvisoService avisoService;

    public AvisoController(AvisoService avisoService) {
        this.avisoService = avisoService;
    }

    @GetMapping
    public ResponseEntity<List<AvisoDto>> listar(@AuthenticationPrincipal UserPrincipal principal) {
        Long professorId = principal != null ? principal.getProfessorId() : null;
        return ResponseEntity.ok(avisoService.listarAvisos(professorId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AvisoDto> buscarPorId(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        Long professorId = principal != null ? principal.getProfessorId() : null;
        return ResponseEntity.ok(avisoService.buscarPorId(id, professorId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DIRETORA', 'ADMINISTRADOR')")
    public ResponseEntity<AvisoDto> criar(@Valid @RequestBody AvisoDto dto, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(avisoService.criarAviso(dto, principal.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRETORA', 'ADMINISTRADOR')")
    public ResponseEntity<AvisoDto> atualizar(@PathVariable Long id, @Valid @RequestBody AvisoDto dto) {
        return ResponseEntity.ok(avisoService.atualizarAviso(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRETORA', 'ADMINISTRADOR')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        avisoService.excluirAviso(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/visualizar")
    public ResponseEntity<Void> registrarLeitura(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        if (principal != null && principal.getProfessorId() != null) {
            avisoService.registrarLeitura(id, principal.getProfessorId());
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/leitura")
    @PreAuthorize("hasAnyRole('DIRETORA', 'ADMINISTRADOR')")
    public ResponseEntity<AvisoLeituraDto> obterRelatorioLeitura(@PathVariable Long id) {
        return ResponseEntity.ok(avisoService.obterRelatorioLeitura(id));
    }
}
