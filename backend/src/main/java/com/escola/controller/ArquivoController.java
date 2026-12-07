package com.escola.controller;

import com.escola.dto.AnexoDto;
import com.escola.entity.Anexo;
import com.escola.entity.CategoriaAnexo;
import com.escola.entity.Usuario;
import com.escola.repository.UsuarioRepository;
import com.escola.security.UserPrincipal;
import com.escola.service.ArquivoService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/arquivos")
public class ArquivoController {

    private final ArquivoService arquivoService;
    private final UsuarioRepository usuarioRepository;

    public ArquivoController(ArquivoService arquivoService, UsuarioRepository usuarioRepository) {
        this.arquivoService = arquivoService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/upload")
    public ResponseEntity<AnexoDto> fazerUpload(@RequestParam("file") MultipartFile file,
                                                @RequestParam("categoria") String categoriaStr,
                                                @AuthenticationPrincipal UserPrincipal principal) {
        Usuario usuario = usuarioRepository.findById(principal.getId()).orElseThrow();
        CategoriaAnexo categoria;
        try {
            categoria = CategoriaAnexo.valueOf(categoriaStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            categoria = CategoriaAnexo.RELATORIO;
        }

        Anexo anexo = arquivoService.armazenarArquivo(file, categoria, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(arquivoService.toDto(anexo));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> baixarArquivo(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        Anexo anexo = arquivoService.buscarPorId(id);
        validarPermissaoArquivo(anexo, principal);

        Resource resource = arquivoService.carregarArquivoComoRecurso(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(anexo.getTipoConteudo()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + anexo.getNomeOriginal() + "\"")
                .body(resource);
    }

    @GetMapping("/{id}/visualizar")
    public ResponseEntity<Resource> visualizarArquivo(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        Anexo anexo = arquivoService.buscarPorId(id);
        validarPermissaoArquivo(anexo, principal);

        Resource resource = arquivoService.carregarArquivoComoRecurso(id);

        String contentType = anexo.getTipoConteudo();
        if (contentType == null || contentType.isEmpty() || contentType.equals("application/octet-stream")) {
            if (anexo.getNomeOriginal().toLowerCase().endsWith(".pdf")) {
                contentType = "application/pdf";
            }
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + anexo.getNomeOriginal() + "\"")
                .body(resource);
    }

    private void validarPermissaoArquivo(Anexo anexo, UserPrincipal principal) {
        if (principal == null) {
            throw new AccessDeniedException("Usuario nao autenticado");
        }

        // Documentos privados (atestados, relatorios, folgas): apenas diretora/admin ou o autor do envio
        if (anexo.getCategoria() == CategoriaAnexo.ATESTADO
                || anexo.getCategoria() == CategoriaAnexo.RELATORIO
                || anexo.getCategoria() == CategoriaAnexo.FOLGA) {
            boolean isDiretoraOuAdmin = principal.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_DIRETORA") || a.getAuthority().equals("ROLE_ADMINISTRADOR"));
            if (!isDiretoraOuAdmin && !anexo.getEnviadoPor().getId().equals(principal.getId())) {
                throw new AccessDeniedException("Acesso negado a documento privado.");
            }
        }
    }
}
