package com.escola.controller;

import com.escola.dto.AtestadoDto;
import com.escola.dto.DecisaoDto;
import com.escola.security.UserPrincipal;
import com.escola.service.AtestadoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/atestados")
public class AtestadoController {

    private final AtestadoService atestadoService;

    public AtestadoController(AtestadoService atestadoService) {
        this.atestadoService = atestadoService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRETORA', 'ADMINISTRADOR')")
    public ResponseEntity<List<AtestadoDto>> listarTodos() {
        return ResponseEntity.ok(atestadoService.listarTodos());
    }

    @GetMapping("/meus")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<List<AtestadoDto>> listarMeus(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(atestadoService.listarPorProfessor(principal.getProfessorId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AtestadoDto> buscarPorId(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        boolean isDiretoraOuAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DIRETORA") || a.getAuthority().equals("ROLE_ADMINISTRADOR"));
        return ResponseEntity.ok(atestadoService.buscarPorId(id, principal.getProfessorId(), isDiretoraOuAdmin));
    }

    @PostMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<AtestadoDto> enviar(@Valid @RequestBody AtestadoDto dto, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(atestadoService.enviar(dto, principal.getProfessorId()));
    }

    @PostMapping("/{id}/decisao")
    @PreAuthorize("hasAnyRole('DIRETORA', 'ADMINISTRADOR')")
    public ResponseEntity<AtestadoDto> avaliar(@PathVariable Long id,
                                              @Valid @RequestBody DecisaoDto decisao,
                                              @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(atestadoService.avaliar(id, decisao, principal.getId()));
    }
}
