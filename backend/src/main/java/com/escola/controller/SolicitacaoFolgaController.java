package com.escola.controller;

import com.escola.dto.DecisaoDto;
import com.escola.dto.SolicitacaoFolgaDto;
import com.escola.security.UserPrincipal;
import com.escola.service.SolicitacaoFolgaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/folgas")
public class SolicitacaoFolgaController {

    private final SolicitacaoFolgaService solicitacaoFolgaService;

    public SolicitacaoFolgaController(SolicitacaoFolgaService solicitacaoFolgaService) {
        this.solicitacaoFolgaService = solicitacaoFolgaService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRETORA', 'ADMINISTRADOR')")
    public ResponseEntity<List<SolicitacaoFolgaDto>> listarTodas() {
        return ResponseEntity.ok(solicitacaoFolgaService.listarTodas());
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<List<SolicitacaoFolgaDto>> listarMinhas(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(solicitacaoFolgaService.listarPorProfessor(principal.getProfessorId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitacaoFolgaDto> buscarPorId(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        SolicitacaoFolgaDto dto = solicitacaoFolgaService.buscarPorId(id);
        boolean isDiretoraOuAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DIRETORA") || a.getAuthority().equals("ROLE_ADMINISTRADOR"));
        if (!isDiretoraOuAdmin && (principal.getProfessorId() == null || !dto.getProfessorId().equals(principal.getProfessorId()))) {
            throw new org.springframework.security.access.AccessDeniedException("Acesso negado a esta solicitacao.");
        }
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<SolicitacaoFolgaDto> solicitar(@Valid @RequestBody SolicitacaoFolgaDto dto,
                                                        @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitacaoFolgaService.solicitar(dto, principal.getProfessorId()));
    }

    @PostMapping("/{id}/decisao")
    @PreAuthorize("hasAnyRole('DIRETORA', 'ADMINISTRADOR')")
    public ResponseEntity<SolicitacaoFolgaDto> avaliar(@PathVariable Long id,
                                                      @Valid @RequestBody DecisaoDto decisao,
                                                      @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(solicitacaoFolgaService.avaliar(id, decisao, principal.getId()));
    }
}
