package com.gym_hub.dto;

import java.util.List;

public record TreinoRequestDTO(
        String nomeTreino,
        Long alunoId,
        String diaSemana,
        List<ExercicioDTO> exercicios
) {}

