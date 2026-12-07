package com.escola.controller;

import com.escola.dto.DashboardStatsDto;
import com.escola.security.UserPrincipal;
import com.escola.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> obterEstatisticas(@AuthenticationPrincipal UserPrincipal principal) {
        String perfil = principal.getPerfil().name();
        Long usuarioId = principal.getId();
        Long professorId = principal.getProfessorId();

        DashboardStatsDto stats = dashboardService.obterMetricas(perfil, usuarioId, professorId);
        return ResponseEntity.ok(stats);
    }
}
