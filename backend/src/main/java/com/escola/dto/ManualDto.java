package com.escola.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class ManualDto {
    private Long id;

    @NotBlank(message = "O titulo e obrigatorio")
    private String titulo;

    private String descricao;
    private String categoria = "Geral";

    @NotNull(message = "O arquivo do manual e obrigatorio")
    private Long anexoId;
    private AnexoDto anexo;

    private Long criadoPorUsuarioId;
    private String criadoPorNome;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
    private boolean ativo = true;

    private Set<Long> setoresIds;
    private List<SetorDto> setores;

    public ManualDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Long getAnexoId() { return anexoId; }
    public void setAnexoId(Long anexoId) { this.anexoId = anexoId; }

    public AnexoDto getAnexo() { return anexo; }
    public void setAnexo(AnexoDto anexo) { this.anexo = anexo; }

    public Long getCriadoPorUsuarioId() { return criadoPorUsuarioId; }
    public void setCriadoPorUsuarioId(Long criadoPorUsuarioId) { this.criadoPorUsuarioId = criadoPorUsuarioId; }

    public String getCriadoPorNome() { return criadoPorNome; }
    public void setCriadoPorNome(String criadoPorNome) { this.criadoPorNome = criadoPorNome; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }

    public LocalDateTime getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(LocalDateTime dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public Set<Long> getSetoresIds() { return setoresIds; }
    public void setSetoresIds(Set<Long> setoresIds) { this.setoresIds = setoresIds; }

    public List<SetorDto> getSetores() { return setores; }
    public void setSetores(List<SetorDto> setores) { this.setores = setores; }
}
