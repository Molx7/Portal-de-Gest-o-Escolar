package com.escola.controller;

import com.escola.dto.ManualDto;
import com.escola.security.UserPrincipal;
import com.escola.service.ManualService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/manuais")
public class ManualController {

    private final ManualService manualService;

    public ManualController(ManualService manualService) {
        this.manualService = manualService;
    }

    @GetMapping
    public ResponseEntity<List<ManualDto>> listarTodos(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal.getPerfil().name().equals("PROFESSOR") && principal.getProfessorId() != null) {
            return ResponseEntity.ok(manualService.listarParaProfessor(principal.getProfessorId()));
        }
        return ResponseEntity.ok(manualService.listarTodos());
    }

    @GetMapping("/meus")
    @PreAuthorize("hasRole('PROFESSOR')")
    public ResponseEntity<List<ManualDto>> listarMeus(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(manualService.listarParaProfessor(principal.getProfessorId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ManualDto> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(manualService.buscarPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ManualDto> criar(@Valid @RequestBody ManualDto dto, @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(manualService.criar(dto, principal.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ManualDto> atualizar(@PathVariable Long id, @Valid @RequestBody ManualDto dto) {
        return ResponseEntity.ok(manualService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        manualService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
