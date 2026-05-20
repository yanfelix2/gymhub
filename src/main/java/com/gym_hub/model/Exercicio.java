package com.gym_hub.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "tb_exercicios")
public class Exercicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String series;
    private String repeticoes;
    private Double carga;
    private String observacao;

    @ManyToOne
    @JoinColumn(name = "treino_id")
    @JsonIgnore
    private Treino treino;

    // Construtores, Getters e Setters


    public Exercicio() {
    }

    public Exercicio(Long id, String nome, String series, String repeticoes, Double carga, String observacao, Treino treino) {
        this.id = id;
        this.nome = nome;
        this.series = series;
        this.repeticoes = repeticoes;
        this.carga = carga;
        this.observacao = observacao;
        this.treino = treino;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getSeries() {
        return series;
    }

    public String getRepeticoes() {
        return repeticoes;
    }

    public Double getCarga() {
        return carga;
    }

    public String getObservacao() {
        return observacao;
    }

    public Treino getTreino() {
        return treino;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setSeries(String series) {
        this.series = series;
    }

    public void setRepeticoes(String repeticoes) {
        this.repeticoes = repeticoes;
    }

    public void setCarga(Double carga) {
        this.carga = carga;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public void setTreino(Treino treino) {
        this.treino = treino;
    }
}