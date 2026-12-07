package com.escola.dto;

import java.time.LocalDate;

public class DocumentoFiltroRequest {
    private Long professorId;
    private Long setorId;
    private String categoria; // "AVISO", "RELATORIO", "ATESTADO", "FOLGA", "MANUAL"
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private String busca;

    public DocumentoFiltroRequest() {}

    public Long getProfessorId() { return professorId; }
    public void setProfessorId(Long professorId) { this.professorId = professorId; }

    public Long getSetorId() { return setorId; }
    public void setSetorId(Long setorId) { this.setorId = setorId; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }

    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }

    public String getBusca() { return busca; }
    public void setBusca(String busca) { this.busca = busca; }
}
