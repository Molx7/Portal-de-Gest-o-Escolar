package com.escola.controller;

import com.escola.dto.ProfessorDto;
import com.escola.service.ProfessorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/professores")
public class ProfessorController {

    private final ProfessorService professorService;

    public ProfessorController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    @GetMapping
    public ResponseEntity<List<ProfessorDto>> listarTodos() {
        return ResponseEntity.ok(professorService.listarTodos());
    }

    @GetMapping("/ativos")
    public ResponseEntity<List<ProfessorDto>> listarAtivos() {
        return ResponseEntity.ok(professorService.listarAtivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfessorDto> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(professorService.buscarPorId(id));
    }

    @GetMapping("/setor/{setorId}")
    public ResponseEntity<List<ProfessorDto>> listarPorSetor(@PathVariable Long setorId) {
        return ResponseEntity.ok(professorService.listarPorSetor(setorId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ProfessorDto> criar(@Valid @RequestBody Map<String, Object> payload) {
        ProfessorDto dto = new ProfessorDto();
        dto.setNome((String) payload.get("nome"));
        dto.setEmail((String) payload.get("email"));
        dto.setMatricula((String) payload.get("matricula"));
        dto.setTelefone((String) payload.get("telefone"));
        dto.setFormacao((String) payload.get("formacao"));
        if (payload.get("dataAdmissao") != null && !((String) payload.get("dataAdmissao")).isEmpty()) {
            dto.setDataAdmissao(java.time.LocalDate.parse((String) payload.get("dataAdmissao")));
        }

        if (payload.get("setoresIds") != null) {
            List<?> ids = (List<?>) payload.get("setoresIds");
            Set<Long> setIds = new java.util.HashSet<>();
            for (Object obj : ids) {
                setIds.add(Long.valueOf(obj.toString()));
            }
            dto.setSetoresIds(setIds);
        }

        String senhaInicial = (String) payload.get("senha");
        return ResponseEntity.status(HttpStatus.CREATED).body(professorService.criar(dto, senhaInicial));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ProfessorDto> atualizar(@PathVariable Long id, @RequestBody ProfessorDto dto) {
        return ResponseEntity.ok(professorService.atualizar(id, dto));
    }

    @PutMapping("/{id}/setores")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> vincularSetores(@PathVariable Long id, @RequestBody Set<Long> setoresIds) {
        professorService.vincularSetores(id, setoresIds);
        return ResponseEntity.noContent().build();
    }
}
