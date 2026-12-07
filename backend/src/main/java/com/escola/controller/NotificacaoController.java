package com.escola.controller;

import com.escola.dto.NotificacaoDto;
import com.escola.security.UserPrincipal;
import com.escola.service.NotificacaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notificacoes")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping
    public ResponseEntity<List<NotificacaoDto>> listarMinhas(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(notificacaoService.listarPorUsuario(principal.getId()));
    }

    @GetMapping("/nao-lidas/count")
    public ResponseEntity<Map<String, Long>> contarNaoLidas(@AuthenticationPrincipal UserPrincipal principal) {
        Map<String, Long> res = new HashMap<>();
        res.put("count", notificacaoService.contarNaoLidas(principal.getId()));
        return ResponseEntity.ok(res);
    }

    @PatchMapping("/{id}/lida")
    public ResponseEntity<Void> marcarComoLida(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        notificacaoService.marcarComoLida(id, principal.getId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/marcar-todas-lidas")
    public ResponseEntity<Void> marcarTodasComoLidas(@AuthenticationPrincipal UserPrincipal principal) {
        notificacaoService.marcarTodasComoLidas(principal.getId());
        return ResponseEntity.noContent().build();
    }
}
