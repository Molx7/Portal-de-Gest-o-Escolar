package com.escola.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public class AvisoDto {
    private Long id;

    @NotBlank(message = "O titulo e obrigatorio")
    private String titulo;

    @NotBlank(message = "O conteudo e obrigatorio")
    private String conteudo;

    private Long anexoId;
    private AnexoDto anexo;
    private Long criadoPorUsuarioId;
    private String criadoPorNome;
    private LocalDateTime dataPublicacao;
    private boolean ativo = true;

    // Campos de controle de leitura
    private boolean lidoPeloUsuario;
    private LocalDateTime dataVisualizacaoUsuario;
    private long totalVisualizacoes;
    private long totalProfessores;

    public AvisoDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getConteudo() { return conteudo; }
    public void setConteudo(String conteudo) { this.conteudo = conteudo; }

    public Long getAnexoId() { return anexoId; }
    public void setAnexoId(Long anexoId) { this.anexoId = anexoId; }

    public AnexoDto getAnexo() { return anexo; }
    public void setAnexo(AnexoDto anexo) { this.anexo = anexo; }

    public Long getCriadoPorUsuarioId() { return criadoPorUsuarioId; }
    public void setCriadoPorUsuarioId(Long criadoPorUsuarioId) { this.criadoPorUsuarioId = criadoPorUsuarioId; }

    public String getCriadoPorNome() { return criadoPorNome; }
    public void setCriadoPorNome(String criadoPorNome) { this.criadoPorNome = criadoPorNome; }

    public LocalDateTime getDataPublicacao() { return dataPublicacao; }
    public void setDataPublicacao(LocalDateTime dataPublicacao) { this.dataPublicacao = dataPublicacao; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public boolean isLidoPeloUsuario() { return lidoPeloUsuario; }
    public void setLidoPeloUsuario(boolean lidoPeloUsuario) { this.lidoPeloUsuario = lidoPeloUsuario; }

    public LocalDateTime getDataVisualizacaoUsuario() { return dataVisualizacaoUsuario; }
    public void setDataVisualizacaoUsuario(LocalDateTime dataVisualizacaoUsuario) { this.dataVisualizacaoUsuario = dataVisualizacaoUsuario; }

    public long getTotalVisualizacoes() { return totalVisualizacoes; }
    public void setTotalVisualizacoes(long totalVisualizacoes) { this.totalVisualizacoes = totalVisualizacoes; }

    public long getTotalProfessores() { return totalProfessores; }
    public void setTotalProfessores(long totalProfessores) { this.totalProfessores = totalProfessores; }
}
