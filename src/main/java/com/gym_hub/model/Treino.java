package com.gym_hub.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "tb_treinos")
public class Treino {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String diaSemana;

    private String nome; // Ex: "Treino A - Peito e Tríceps"

    @ManyToOne
    @JoinColumn(name = "aluno_id")
    @JsonIgnore
    private Usuario aluno;

    // Em Treino.java
    // Dentro de com.gym_hub.model.Treino
    @OneToMany(mappedBy = "treino", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    private List<Exercicio> exercicios;

    public Treino() {
    }

    public Treino(Long id, String nome, Usuario aluno, List<Exercicio> exercicios, String diaSemana) {
        this.id = id;
        this.nome = nome;
        this.aluno = aluno;
        this.exercicios = exercicios;
        this.diaSemana = diaSemana;
    }

    public String getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(String diaSemana) {
        this.diaSemana = diaSemana;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Usuario getAluno() {
        return aluno;
    }

    public List<Exercicio> getExercicios() {
        return exercicios;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setAluno(Usuario aluno) {
        this.aluno = aluno;
    }

    public void setExercicios(List<Exercicio> exercicios) {
        this.exercicios = exercicios;
    }
}