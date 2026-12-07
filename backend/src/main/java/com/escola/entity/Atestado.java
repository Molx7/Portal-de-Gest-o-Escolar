package com.escola.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "atestados")
public class Atestado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "professor_id", nullable = false)
    private Professor professor;

    @Column(name = "data_envio", nullable = false, updatable = false)
    private LocalDateTime dataEnvio = LocalDateTime.now();

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "dias_afastamento", nullable = false)
    private int diasAfastamento = 1;

    @Column(name = "crm_medico", length = 50)
    private String crmMedico;

    @Column(length = 255)
    private String motivo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "anexo_id", nullable = false)
    private Anexo anexo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusAtestado status = StatusAtestado.PENDENTE;

    @Column(name = "data_decisao")
    private LocalDateTime dataDecisao;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "avaliado_por_usuario_id")
    private Usuario avaliadoPor;

    @Column(columnDefinition = "TEXT")
    private String justificativa;

    public Atestado() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Professor getProfessor() { return professor; }
    public void setProfessor(Professor professor) { this.professor = professor; }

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

    public Anexo getAnexo() { return anexo; }
    public void setAnexo(Anexo anexo) { this.anexo = anexo; }

    public StatusAtestado getStatus() { return status; }
    public void setStatus(StatusAtestado status) { this.status = status; }

    public LocalDateTime getDataDecisao() { return dataDecisao; }
    public void setDataDecisao(LocalDateTime dataDecisao) { this.dataDecisao = dataDecisao; }

    public Usuario getAvaliadoPor() { return avaliadoPor; }
    public void setAvaliadoPor(Usuario avaliadoPor) { this.avaliadoPor = avaliadoPor; }

    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }
}
