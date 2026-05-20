package com.gym_hub.dto;

import com.gym_hub.model.TipoUsuario;

import java.time.LocalDate;

public record UsuarioRequestDTO(
        String nome,
        String email,
        String senha,
        TipoUsuario tipo, // Aqui ele escolhe ALUNO ou PERSONAL
        Double valorMensalidade,
        LocalDate dataNascimento,
        Double peso,
        Double altura,
        String condicoesSaude,
        String celular,
        String cref,// Campo opcional, usado se for Aluno
        String fotoPerfil // <-- NOVO CAMPO
) {}