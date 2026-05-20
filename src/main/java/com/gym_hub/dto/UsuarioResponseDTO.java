package com.gym_hub.dto;

import com.gym_hub.model.TipoUsuario;

import java.time.LocalDate;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        TipoUsuario tipo,
        LocalDate dataNascimento,
        Double peso,
        Double altura,
        String condicoesSaude,
        String celular,
        String cref,
        String fotoPerfil // <-- NOVO CAMPO
) {}