package com.escola.controller;

import com.escola.dto.ProfessorDto;
import com.escola.dto.SetorDto;
import com.escola.service.ProfessorService;
import com.escola.service.SetorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/setores")
public class SetorController {

    private final SetorService setorService;
    private final ProfessorService professorService;

    public SetorController(SetorService setorService, ProfessorService professorService) {
        this.setorService = setorService;
        this.professorService = professorService;
    }

    @GetMapping
    public ResponseEntity<List<SetorDto>> listarTodos() {
        return ResponseEntity.ok(setorService.listarTodos());
    }

    @GetMapping("/ativos")
    public ResponseEntity<List<SetorDto>> listarAtivos() {
        return ResponseEntity.ok(setorService.listarAtivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SetorDto> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(setorService.buscarPorId(id));
    }

    @GetMapping("/{id}/professores")
    public ResponseEntity<List<ProfessorDto>> listarProfessoresDoSetor(@PathVariable Long id) {
        return ResponseEntity.ok(professorService.listarPorSetor(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<SetorDto> criar(@Valid @RequestBody SetorDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(setorService.criar(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<SetorDto> atualizar(@PathVariable Long id, @Valid @RequestBody SetorDto dto) {
        return ResponseEntity.ok(setorService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        setorService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
