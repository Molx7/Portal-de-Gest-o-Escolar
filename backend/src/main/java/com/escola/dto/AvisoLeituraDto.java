package com.escola.dto;

import java.time.LocalDateTime;
import java.util.List;

public class AvisoLeituraDto {
    private Long avisoId;
    private String titulo;
    private LocalDateTime dataPublicacao;
    private long totalProfessores;
    private long totalLidos;
    private long totalNaoLidos;
    private List<ProfessorLeituraItem> professoresLidos;
    private List<ProfessorLeituraItem> professoresPendentes;

    public AvisoLeituraDto() {}

    public static class ProfessorLeituraItem {
        private Long professorId;
        private String nome;
        private String matricula;
        private LocalDateTime dataVisualizacao;
        private boolean visualizado;

        public ProfessorLeituraItem() {}
        public ProfessorLeituraItem(Long professorId, String nome, String matricula, LocalDateTime dataVisualizacao, boolean visualizado) {
            this.professorId = professorId;
            this.nome = nome;
            this.matricula = matricula;
            this.dataVisualizacao = dataVisualizacao;
            this.visualizado = visualizado;
        }

        public Long getProfessorId() { return professorId; }
        public void setProfessorId(Long professorId) { this.professorId = professorId; }

        public String getNome() { return nome; }
        public void setNome(String nome) { this.nome = nome; }

        public String getMatricula() { return matricula; }
        public void setMatricula(String matricula) { this.matricula = matricula; }

        public LocalDateTime getDataVisualizacao() { return dataVisualizacao; }
        public void setDataVisualizacao(LocalDateTime dataVisualizacao) { this.dataVisualizacao = dataVisualizacao; }

        public boolean isVisualizado() { return visualizado; }
        public void setVisualizado(boolean visualizado) { this.visualizado = visualizado; }
    }

    public Long getAvisoId() { return avisoId; }
    public void setAvisoId(Long avisoId) { this.avisoId = avisoId; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public LocalDateTime getDataPublicacao() { return dataPublicacao; }
    public void setDataPublicacao(LocalDateTime dataPublicacao) { this.dataPublicacao = dataPublicacao; }

    public long getTotalProfessores() { return totalProfessores; }
    public void setTotalProfessores(long totalProfessores) { this.totalProfessores = totalProfessores; }

    public long getTotalLidos() { return totalLidos; }
    public void setTotalLidos(long totalLidos) { this.totalLidos = totalLidos; }

    public long getTotalNaoLidos() { return totalNaoLidos; }
    public void setTotalNaoLidos(long totalNaoLidos) { this.totalNaoLidos = totalNaoLidos; }

    public List<ProfessorLeituraItem> getProfessoresLidos() { return professoresLidos; }
    public void setProfessoresLidos(List<ProfessorLeituraItem> professoresLidos) { this.professoresLidos = professoresLidos; }

    public List<ProfessorLeituraItem> getProfessoresPendentes() { return professoresPendentes; }
    public void setProfessoresPendentes(List<ProfessorLeituraItem> professoresPendentes) { this.professoresPendentes = professoresPendentes; }
}
