package com.gym_hub.dto;

import java.time.LocalDateTime;

public class ChatMessage {
    private Long id;
    private Long remetenteId;
    private String remetenteNome;
    private String remetenteFoto;
    private Long destinatarioId;
    private String conteudo;
    private LocalDateTime dataHora;
    private Boolean lida;

    public ChatMessage() {}

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRemetenteId() { return remetenteId; }
    public void setRemetenteId(Long remetenteId) { this.remetenteId = remetenteId; }
    public String getRemetenteNome() { return remetenteNome; }
    public void setRemetenteNome(String remetenteNome) { this.remetenteNome = remetenteNome; }
    public String getRemetenteFoto() { return remetenteFoto; }
    public void setRemetenteFoto(String remetenteFoto) { this.remetenteFoto = remetenteFoto; }
    public Long getDestinatarioId() { return destinatarioId; }
    public void setDestinatarioId(Long destinatarioId) { this.destinatarioId = destinatarioId; }
    public String getConteudo() { return conteudo; }
    public void setConteudo(String conteudo) { this.conteudo = conteudo; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
    public Boolean getLida() { return lida; }
    public void setLida(Boolean lida) { this.lida = lida; }
}