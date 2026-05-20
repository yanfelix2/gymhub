package com.gym_hub.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tb_conexoes")
public class Conexao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "aluno_id")
    private Usuario aluno;

    @ManyToOne
    @JoinColumn(name = "personal_id")
    private Usuario personal;

    @Enumerated(EnumType.STRING)
    private StatusConexao status; // PENDENTE, ACEITO, REJEITADO

    public Conexao() {
    }

    public Conexao(Long id, Usuario aluno, Usuario personal, StatusConexao status) {
        this.id = id;
        this.aluno = aluno;
        this.personal = personal;
        this.status = status;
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

    public Usuario getPersonal() {
        return personal;
    }

    public void setPersonal(Usuario personal) {
        this.personal = personal;
    }

    public StatusConexao getStatus() {
        return status;
    }

    public void setStatus(StatusConexao status) {
        this.status = status;
    }
}