package com.escola.dto;

import com.escola.entity.StatusFolga;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class SolicitacaoFolgaDto {
    private Long id;
    private Long professorId;
    private String professorNome;
    private String professorMatricula;

    private LocalDateTime dataSolicitacao;

    @NotNull(message = "A data desejada e obrigatoria")
    private LocalDate dataDesejada;

    @NotBlank(message = "O motivo e obrigatorio")
    private String motivo;

    private Long anexoId;
    private AnexoDto anexo;

    private StatusFolga status;
    private LocalDateTime dataDecisao;
    private Long avaliadoPorUsuarioId;
    private String avaliadoPorNome;
    private String justificativa;

    public SolicitacaoFolgaDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProfessorId() { return professorId; }
    public void setProfessorId(Long professorId) { this.professorId = professorId; }

    public String getProfessorNome() { return professorNome; }
    public void setProfessorNome(String professorNome) { this.professorNome = professorNome; }

    public String getProfessorMatricula() { return professorMatricula; }
    public void setProfessorMatricula(String professorMatricula) { this.professorMatricula = professorMatricula; }

    public LocalDateTime getDataSolicitacao() { return dataSolicitacao; }
    public void setDataSolicitacao(LocalDateTime dataSolicitacao) { this.dataSolicitacao = dataSolicitacao; }

    public LocalDate getDataDesejada() { return dataDesejada; }
    public void setDataDesejada(LocalDate dataDesejada) { this.dataDesejada = dataDesejada; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public Long getAnexoId() { return anexoId; }
    public void setAnexoId(Long anexoId) { this.anexoId = anexoId; }

    public AnexoDto getAnexo() { return anexo; }
    public void setAnexo(AnexoDto anexo) { this.anexo = anexo; }

    public StatusFolga getStatus() { return status; }
    public void setStatus(StatusFolga status) { this.status = status; }

    public LocalDateTime getDataDecisao() { return dataDecisao; }
    public void setDataDecisao(LocalDateTime dataDecisao) { this.dataDecisao = dataDecisao; }

    public Long getAvaliadoPorUsuarioId() { return avaliadoPorUsuarioId; }
    public void setAvaliadoPorUsuarioId(Long avaliadoPorUsuarioId) { this.avaliadoPorUsuarioId = avaliadoPorUsuarioId; }

    public String getAvaliadoPorNome() { return avaliadoPorNome; }
    public void setAvaliadoPorNome(String avaliadoPorNome) { this.avaliadoPorNome = avaliadoPorNome; }

    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }
}
