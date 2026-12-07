package com.escola.controller;

import com.escola.dto.RelatorioDto;
import com.escola.security.UserPrincipal;
import com.escola.service.RelatorioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRETORA', 'ADMINISTRADOR')")
    public ResponseEntity<List<RelatorioDto>> listarTodos() {
        return ResponseEntity.ok(relatorioService.listarTodos());
    }

    @GetMapping("/meus")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<List<RelatorioDto>> listarMeus(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(relatorioService.listarPorProfessor(principal.getProfessorId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RelatorioDto> buscarPorId(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        RelatorioDto dto = relatorioService.buscarPorId(id);
        boolean isDiretoraOuAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DIRETORA") || a.getAuthority().equals("ROLE_ADMINISTRADOR"));
        if (!isDiretoraOuAdmin && (principal.getProfessorId() == null || !dto.getProfessorId().equals(principal.getProfessorId()))) {
            throw new org.springframework.security.access.AccessDeniedException("Acesso negado a este relatorio.");
        }
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<RelatorioDto> enviar(@Valid @RequestBody RelatorioDto dto,
                                              @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(relatorioService.enviarRelatorio(dto, principal.getProfessorId()));
    }
}
