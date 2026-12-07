package com.escola.dto;

import com.escola.entity.StatusAtestado;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class AtestadoDto {
    private Long id;
    private Long professorId;
    private String professorNome;
    private String professorMatricula;

    private LocalDateTime dataEnvio;

    @NotNull(message = "A data de inicio e obrigatoria")
    private LocalDate dataInicio;

    private int diasAfastamento = 1;
    private String crmMedico;
    private String motivo;

    @NotNull(message = "O anexo do atestado e obrigatorio")
    private Long anexoId;
    private AnexoDto anexo;

    private StatusAtestado status;
    private LocalDateTime dataDecisao;
    private Long avaliadoPorUsuarioId;
    private String avaliadoPorNome;
    private String justificativa;

    public AtestadoDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProfessorId() { return professorId; }
    public void setProfessorId(Long professorId) { this.professorId = professorId; }

    public String getProfessorNome() { return professorNome; }
    public void setProfessorNome(String professorNome) { this.professorNome = professorNome; }

    public String getProfessorMatricula() { return professorMatricula; }
    public void setProfessorMatricula(String professorMatricula) { this.professorMatricula = professorMatricula; }

    public LocalDateTime getDataEnvio() { return dataEnvio; }
    public void setDataEnvio(LocalDateTime dataEnvio) { this.dataEnvio = dataEnvio; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }

    public int getDiasAfastamento() { return diasAfastamento; }
    public void setDiasAfastamento(int diasAfastamento) { this.diasAfastamento = diasAfastamento; }

    public String getCrmMedico() { return crmMedico; }
    public void setCrmMedico(String crmMedico) { this.crmMedico = crmMedico; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public Long getAnexoId() { return anexoId; }
    public void setAnexoId(Long anexoId) { this.anexoId = anexoId; }

    public AnexoDto getAnexo() { return anexo; }
    public void setAnexo(AnexoDto anexo) { this.anexo = anexo; }

    public StatusAtestado getStatus() { return status; }
    public void setStatus(StatusAtestado status) { this.status = status; }

    public LocalDateTime getDataDecisao() { return dataDecisao; }
    public void setDataDecisao(LocalDateTime dataDecisao) { this.dataDecisao = dataDecisao; }

    public Long getAvaliadoPorUsuarioId() { return avaliadoPorUsuarioId; }
    public void setAvaliadoPorUsuarioId(Long avaliadoPorUsuarioId) { this.avaliadoPorUsuarioId = avaliadoPorUsuarioId; }

    public String getAvaliadoPorNome() { return avaliadoPorNome; }
    public void setAvaliadoPorNome(String avaliadoPorNome) { this.avaliadoPorNome = avaliadoPorNome; }

    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }
}
