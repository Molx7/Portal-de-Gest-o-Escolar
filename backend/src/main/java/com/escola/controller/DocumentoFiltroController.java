package com.escola.controller;

import com.escola.dto.DocumentoFiltroRequest;
import com.escola.dto.DocumentoItemDto;
import com.escola.security.UserPrincipal;
import com.escola.service.DocumentoFiltroService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/documentos")
public class DocumentoFiltroController {

    private final DocumentoFiltroService documentoFiltroService;

    public DocumentoFiltroController(DocumentoFiltroService documentoFiltroService) {
        this.documentoFiltroService = documentoFiltroService;
    }

    @PostMapping("/filtros")
    public ResponseEntity<List<DocumentoItemDto>> filtrarDocumentos(@RequestBody DocumentoFiltroRequest filtro,
                                                                   @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(documentoFiltroService.filtrarDocumentos(filtro, principal.getPerfil(), principal.getProfessorId()));
    }
}
