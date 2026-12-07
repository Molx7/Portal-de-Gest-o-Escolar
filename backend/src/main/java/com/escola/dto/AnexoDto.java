package com.escola.dto;

import com.escola.entity.CategoriaAnexo;
import java.time.LocalDateTime;

public class AnexoDto {
    private Long id;
    private String nomeOriginal;
    private String nomeArquivo;
    private String tipoConteudo;
    private Long tamanho;
    private CategoriaAnexo categoria;
    private LocalDateTime dataEnvio;
    private String enviadoPorNome;

    public AnexoDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNomeOriginal() { return nomeOriginal; }
    public void setNomeOriginal(String nomeOriginal) { this.nomeOriginal = nomeOriginal; }

    public String getNomeArquivo() { return nomeArquivo; }
    public void setNomeArquivo(String nomeArquivo) { this.nomeArquivo = nomeArquivo; }

    public String getTipoConteudo() { return tipoConteudo; }
    public void setTipoConteudo(String tipoConteudo) { this.tipoConteudo = tipoConteudo; }

    public Long getTamanho() { return tamanho; }
    public void setTamanho(Long tamanho) { this.tamanho = tamanho; }

    public CategoriaAnexo getCategoria() { return categoria; }
    public void setCategoria(CategoriaAnexo categoria) { this.categoria = categoria; }

    public LocalDateTime getDataEnvio() { return dataEnvio; }
    public void setDataEnvio(LocalDateTime dataEnvio) { this.dataEnvio = dataEnvio; }

    public String getEnviadoPorNome() { return enviadoPorNome; }
    public void setEnviadoPorNome(String enviadoPorNome) { this.enviadoPorNome = enviadoPorNome; }
}
