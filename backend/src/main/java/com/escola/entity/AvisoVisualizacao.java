package com.escola.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "avisos_visualizacoes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"aviso_id", "professor_id"})
})
public class AvisoVisualizacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aviso_id", nullable = false)
    private Aviso aviso;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "professor_id", nullable = false)
    private Professor professor;

    @Column(name = "data_visualizacao", nullable = false, updatable = false)
    private LocalDateTime dataVisualizacao = LocalDateTime.now();

    public AvisoVisualizacao() {}

    public AvisoVisualizacao(Aviso aviso, Professor professor) {
        this.aviso = aviso;
        this.professor = professor;
        this.dataVisualizacao = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Aviso getAviso() { return aviso; }
    public void setAviso(Aviso aviso) { this.aviso = aviso; }

    public Professor getProfessor() { return professor; }
    public void setProfessor(Professor professor) { this.professor = professor; }

    public LocalDateTime getDataVisualizacao() { return dataVisualizacao; }
    public void setDataVisualizacao(LocalDateTime dataVisualizacao) { this.dataVisualizacao = dataVisualizacao; }
}
