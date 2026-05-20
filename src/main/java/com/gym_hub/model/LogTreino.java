package com.gym_hub.model;


import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "tb_logs_treino")
public class LogTreino {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Usuario aluno;

    @ManyToOne
    private Treino treino;

    private LocalDate data;
    private Double pesoUtilizado;
    private Integer repeticoesFeitas;
    private Integer caloriasGastas;
    private String feedbackAluno; // Ex: "Senti dor no ombro" ou "Foi fácil"

    public LogTreino() {
    }

    public LogTreino(Long id, Usuario aluno, Treino treino, LocalDate data, Double pesoUtilizado, Integer repeticoesFeitas, Integer caloriasGastas, String feedbackAluno) {
        this.id = id;
        this.aluno = aluno;
        this.treino = treino;
        this.data = data;
        this.pesoUtilizado = pesoUtilizado;
        this.repeticoesFeitas = repeticoesFeitas;
        this.caloriasGastas = caloriasGastas;
        this.feedbackAluno = feedbackAluno;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getAluno() {
        return aluno;
    }

    public void setAluno(Usuario aluno) {
        this.aluno = aluno;
    }

    public Treino getTreino() {
        return treino;
    }

    public void setTreino(Treino treino) {
        this.treino = treino;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public Double getPesoUtilizado() {
        return pesoUtilizado;
    }

    public void setPesoUtilizado(Double pesoUtilizado) {
        this.pesoUtilizado = pesoUtilizado;
    }

    public Integer getRepeticoesFeitas() {
        return repeticoesFeitas;
    }

    public void setRepeticoesFeitas(Integer repeticoesFeitas) {
        this.repeticoesFeitas = repeticoesFeitas;
    }

    public Integer getCaloriasGastas() {
        return caloriasGastas;
    }

    public void setCaloriasGastas(Integer caloriasGastas) {
        this.caloriasGastas = caloriasGastas;
    }

    public String getFeedbackAluno() {
        return feedbackAluno;
    }

    public void setFeedbackAluno(String feedbackAluno) {
        this.feedbackAluno = feedbackAluno;
    }
}