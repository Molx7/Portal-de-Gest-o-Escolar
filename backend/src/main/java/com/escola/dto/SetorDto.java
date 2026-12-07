package com.escola.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public class SetorDto {
    private Long id;

    @NotBlank(message = "O nome do setor e obrigatorio")
    private String nome;

    @NotBlank(message = "A sigla do setor e obrigatoria")
    private String sigla;

    private String descricao;
    private boolean ativo = true;
    private LocalDateTime dataCriacao;
    private int quantidadeProfessores;

    public SetorDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getSigla() { return sigla; }
    public void setSigla(String sigla) { this.sigla = sigla; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }

    public int getQuantidadeProfessores() { return quantidadeProfessores; }
    public void setQuantidadeProfessores(int quantidadeProfessores) { this.quantidadeProfessores = quantidadeProfessores; }
}
