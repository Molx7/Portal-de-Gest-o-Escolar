package com.escola.dto;

import java.util.Map;

public class DashboardStatsDto {
    private String perfil;
    private Map<String, Object> metricas;

    public DashboardStatsDto() {}
    public DashboardStatsDto(String perfil, Map<String, Object> metricas) {
        this.perfil = perfil;
        this.metricas = metricas;
    }

    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }

    public Map<String, Object> getMetricas() { return metricas; }
    public void setMetricas(Map<String, Object> metricas) { this.metricas = metricas; }
}
