package com.escola.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class SolicitacaoRelatorioDto {
    private Long id;

    @NotBlank(message = "O titulo e obrigatorio")
    private String titulo;

    @NotBlank(message = "A descricao e obrigatoria")
    private String descricao;

    private LocalDateTime dataCriacao;

    @NotNull(message = "O prazo final e obrigatorio")
    private LocalDateTime prazoFinal;

    private Long criadoPorUsuarioId;
    private String criadoPorNome;
    private boolean ativo = true;

    private Set<Long> destinatariosIds;
    private List<DestinatarioStatusDto> destinatariosStatus;

    // Indicadores para a listagem
    private boolean vencido;
    private int totalDestinatarios;
    private int totalEntregues;
    private int totalPendentes;
    private int totalAtrasados;

    // Status individual do professor solicitante (quando consultado por professor)
    private String meuStatus; // "ENTREGUE", "ENTREGUE_COM_ATRASO", "PENDENTE", "ATRASADO"
    private Long meuRelatorioId;

    public SolicitacaoRelatorioDto() {}

    public static class DestinatarioStatusDto {
        private Long professorId;
        private String nomeProfessor;
        private String matricula;
        private String status; // "ENTREGUE", "ENTREGUE_COM_ATRASO", "PENDENTE", "ATRASADO"
        private LocalDateTime dataEnvio;
        private Long relatorioId;
        private String anexoNome;
        private Long anexoId;

        public DestinatarioStatusDto() {}

        public Long getProfessorId() { return professorId; }
        public void setProfessorId(Long professorId) { this.professorId = professorId; }

        public String getNomeProfessor() { return nomeProfessor; }
        public void setNomeProfessor(String nomeProfessor) { this.nomeProfessor = nomeProfessor; }

        public String getMatricula() { return matricula; }
        public void setMatricula(String matricula) { this.matricula = matricula; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public LocalDateTime getDataEnvio() { return dataEnvio; }
        public void setDataEnvio(LocalDateTime dataEnvio) { this.dataEnvio = dataEnvio; }

        public Long getRelatorioId() { return relatorioId; }
        public void setRelatorioId(Long relatorioId) { this.relatorioId = relatorioId; }

        public String getAnexoNome() { return anexoNome; }
        public void setAnexoNome(String anexoNome) { this.anexoNome = anexoNome; }

        public Long getAnexoId() { return anexoId; }
        public void setAnexoId(Long anexoId) { this.anexoId = anexoId; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }

    public LocalDateTime getPrazoFinal() { return prazoFinal; }
    public void setPrazoFinal(LocalDateTime prazoFinal) { this.prazoFinal = prazoFinal; }

    public Long getCriadoPorUsuarioId() { return criadoPorUsuarioId; }
    public void setCriadoPorUsuarioId(Long criadoPorUsuarioId) { this.criadoPorUsuarioId = criadoPorUsuarioId; }

    public String getCriadoPorNome() { return criadoPorNome; }
    public void setCriadoPorNome(String criadoPorNome) { this.criadoPorNome = criadoPorNome; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public Set<Long> getDestinatariosIds() { return destinatariosIds; }
    public void setDestinatariosIds(Set<Long> destinatariosIds) { this.destinatariosIds = destinatariosIds; }

    public List<DestinatarioStatusDto> getDestinatariosStatus() { return destinatariosStatus; }
    public void setDestinatariosStatus(List<DestinatarioStatusDto> destinatariosStatus) { this.destinatariosStatus = destinatariosStatus; }

    public boolean isVencido() { return vencido; }
    public void setVencido(boolean vencido) { this.vencido = vencido; }

    public int getTotalDestinatarios() { return totalDestinatarios; }
    public void setTotalDestinatarios(int totalDestinatarios) { this.totalDestinatarios = totalDestinatarios; }

    public int getTotalEntregues() { return totalEntregues; }
    public void setTotalEntregues(int totalEntregues) { this.totalEntregues = totalEntregues; }

    public int getTotalPendentes() { return totalPendentes; }
    public void setTotalPendentes(int totalPendentes) { this.totalPendentes = totalPendentes; }

    public int getTotalAtrasados() { return totalAtrasados; }
    public void setTotalAtrasados(int totalAtrasados) { this.totalAtrasados = totalAtrasados; }

    public String getMeuStatus() { return meuStatus; }
    public void setMeuStatus(String meuStatus) { this.meuStatus = meuStatus; }

    public Long getMeuRelatorioId() { return meuRelatorioId; }
    public void setMeuRelatorioId(Long meuRelatorioId) { this.meuRelatorioId = meuRelatorioId; }
}
