package com.escola.dto;

import com.escola.entity.StatusRelatorio;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class RelatorioDto {
    private Long id;
    private Long solicitacaoId;
    private String solicitacaoTitulo;
    private LocalDateTime solicitacaoPrazoFinal;

    private Long professorId;
    private String professorNome;
    private String professorMatricula;

    @NotBlank(message = "O titulo do relatorio e obrigatorio")
    private String titulo;

    private String descricao;

    @NotNull(message = "O anexo e obrigatorio")
    private Long anexoId;
    private AnexoDto anexo;

    private LocalDateTime dataEnvio;
    private StatusRelatorio status;

    public RelatorioDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSolicitacaoId() { return solicitacaoId; }
    public void setSolicitacaoId(Long solicitacaoId) { this.solicitacaoId = solicitacaoId; }

    public String getSolicitacaoTitulo() { return solicitacaoTitulo; }
    public void setSolicitacaoTitulo(String solicitacaoTitulo) { this.solicitacaoTitulo = solicitacaoTitulo; }

    public LocalDateTime getSolicitacaoPrazoFinal() { return solicitacaoPrazoFinal; }
    public void setSolicitacaoPrazoFinal(LocalDateTime solicitacaoPrazoFinal) { this.solicitacaoPrazoFinal = solicitacaoPrazoFinal; }

    public Long getProfessorId() { return professorId; }
    public void setProfessorId(Long professorId) { this.professorId = professorId; }

    public String getProfessorNome() { return professorNome; }
    public void setProfessorNome(String professorNome) { this.professorNome = professorNome; }

    public String getProfessorMatricula() { return professorMatricula; }
    public void setProfessorMatricula(String professorMatricula) { this.professorMatricula = professorMatricula; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Long getAnexoId() { return anexoId; }
    public void setAnexoId(Long anexoId) { this.anexoId = anexoId; }

    public AnexoDto getAnexo() { return anexo; }
    public void setAnexo(AnexoDto anexo) { this.anexo = anexo; }

    public LocalDateTime getDataEnvio() { return dataEnvio; }
    public void setDataEnvio(LocalDateTime dataEnvio) { this.dataEnvio = dataEnvio; }

    public StatusRelatorio getStatus() { return status; }
    public void setStatus(StatusRelatorio status) { this.status = status; }
}
