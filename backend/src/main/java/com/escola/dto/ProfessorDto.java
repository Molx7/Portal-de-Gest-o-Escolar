package com.escola.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class ProfessorDto {
    private Long id;
    private Long usuarioId;
    private String nome;
    private String email;
    private String matricula;
    private String telefone;
    private String formacao;
    private LocalDate dataAdmissao;
    private boolean ativo;
    private LocalDateTime dataCriacao;
    private Set<Long> setoresIds;
    private List<SetorDto> setores;

    public ProfessorDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getFormacao() { return formacao; }
    public void setFormacao(String formacao) { this.formacao = formacao; }

    public LocalDate getDataAdmissao() { return dataAdmissao; }
    public void setDataAdmissao(LocalDate dataAdmissao) { this.dataAdmissao = dataAdmissao; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }

    public Set<Long> getSetoresIds() { return setoresIds; }
    public void setSetoresIds(Set<Long> setoresIds) { this.setoresIds = setoresIds; }

    public List<SetorDto> getSetores() { return setores; }
    public void setSetores(List<SetorDto> setores) { this.setores = setores; }
}
