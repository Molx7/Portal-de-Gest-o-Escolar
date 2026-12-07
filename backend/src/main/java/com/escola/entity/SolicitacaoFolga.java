package com.escola.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitacoes_folgas")
public class SolicitacaoFolga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "professor_id", nullable = false)
    private Professor professor;

    @Column(name = "data_solicitacao", nullable = false, updatable = false)
    private LocalDateTime dataSolicitacao = LocalDateTime.now();

    @Column(name = "data_desejada", nullable = false)
    private LocalDate dataDesejada;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String motivo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "anexo_id")
    private Anexo anexo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusFolga status = StatusFolga.PENDENTE;

    @Column(name = "data_decisao")
    private LocalDateTime dataDecisao;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "avaliado_por_usuario_id")
    private Usuario avaliadoPor;

    @Column(columnDefinition = "TEXT")
    private String justificativa;

    public SolicitacaoFolga() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Professor getProfessor() { return professor; }
    public void setProfessor(Professor professor) { this.professor = professor; }

    public LocalDateTime getDataSolicitacao() { return dataSolicitacao; }
    public void setDataSolicitacao(LocalDateTime dataSolicitacao) { this.dataSolicitacao = dataSolicitacao; }

    public LocalDate getDataDesejada() { return dataDesejada; }
    public void setDataDesejada(LocalDate dataDesejada) { this.dataDesejada = dataDesejada; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public Anexo getAnexo() { return anexo; }
    public void setAnexo(Anexo anexo) { this.anexo = anexo; }

    public StatusFolga getStatus() { return status; }
    public void setStatus(StatusFolga status) { this.status = status; }

    public LocalDateTime getDataDecisao() { return dataDecisao; }
    public void setDataDecisao(LocalDateTime dataDecisao) { this.dataDecisao = dataDecisao; }

    public Usuario getAvaliadoPor() { return avaliadoPor; }
    public void setAvaliadoPor(Usuario avaliadoPor) { this.avaliadoPor = avaliadoPor; }

    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }
}
