package com.escola.controller;

import com.escola.dto.SolicitacaoRelatorioDto;
import com.escola.security.UserPrincipal;
import com.escola.service.SolicitacaoRelatorioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitacoes-relatorios")
public class SolicitacaoRelatorioController {

    private final SolicitacaoRelatorioService solicitacaoRelatorioService;

    public SolicitacaoRelatorioController(SolicitacaoRelatorioService solicitacaoRelatorioService) {
        this.solicitacaoRelatorioService = solicitacaoRelatorioService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRETORA', 'ADMINISTRADOR')")
    public ResponseEntity<List<SolicitacaoRelatorioDto>> listar(@AuthenticationPrincipal UserPrincipal principal) {
        Long professorId = principal != null ? principal.getProfessorId() : null;
        return ResponseEntity.ok(solicitacaoRelatorioService.listarTodas(professorId));
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<List<SolicitacaoRelatorioDto>> listarMinhas(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(solicitacaoRelatorioService.listarParaProfessor(principal.getProfessorId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitacaoRelatorioDto> buscarPorId(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        Long professorId = principal != null ? principal.getProfessorId() : null;
        return ResponseEntity.ok(solicitacaoRelatorioService.buscarPorId(id, professorId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DIRETORA', 'ADMINISTRADOR')")
    public ResponseEntity<SolicitacaoRelatorioDto> criar(@Valid @RequestBody SolicitacaoRelatorioDto dto,
                                                        @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitacaoRelatorioService.criar(dto, principal.getId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRETORA', 'ADMINISTRADOR')")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        solicitacaoRelatorioService.cancelar(id);
        return ResponseEntity.noContent().build();
    }
}
