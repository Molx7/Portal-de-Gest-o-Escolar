package com.escola.dto;

import java.time.LocalDateTime;

public class DocumentoItemDto {
    private Long anexoId;
    private String nomeOriginal;
    private String categoria;
    private String tipoConteudo;
    private Long tamanho;
    private LocalDateTime dataEnvio;
    private String autorNome;
    private String professorMatricula;
    private String setorNome;
    private String tituloReferencia;
    private String statusReferencia;

    public DocumentoItemDto() {}

    public Long getAnexoId() { return anexoId; }
    public void setAnexoId(Long anexoId) { this.anexoId = anexoId; }

    public String getNomeOriginal() { return nomeOriginal; }
    public void setNomeOriginal(String nomeOriginal) { this.nomeOriginal = nomeOriginal; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getTipoConteudo() { return tipoConteudo; }
    public void setTipoConteudo(String tipoConteudo) { this.tipoConteudo = tipoConteudo; }

    public Long getTamanho() { return tamanho; }
    public void setTamanho(Long tamanho) { this.tamanho = tamanho; }

    public LocalDateTime getDataEnvio() { return dataEnvio; }
    public void setDataEnvio(LocalDateTime dataEnvio) { this.dataEnvio = dataEnvio; }

    public String getAutorNome() { return autorNome; }
    public void setAutorNome(String autorNome) { this.autorNome = autorNome; }

    public String getProfessorMatricula() { return professorMatricula; }
    public void setProfessorMatricula(String professorMatricula) { this.professorMatricula = professorMatricula; }

    public String getSetorNome() { return setorNome; }
    public void setSetorNome(String setorNome) { this.setorNome = setorNome; }

    public String getTituloReferencia() { return tituloReferencia; }
    public void setTituloReferencia(String tituloReferencia) { this.tituloReferencia = tituloReferencia; }

    public String getStatusReferencia() { return statusReferencia; }
    public void setStatusReferencia(String statusReferencia) { this.statusReferencia = statusReferencia; }
}
