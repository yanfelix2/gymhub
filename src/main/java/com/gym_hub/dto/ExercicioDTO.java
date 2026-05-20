package com.gym_hub.dto;

public record ExercicioDTO(
        String nome,
        String series,
        String repeticoes,
        Double carga,
        String observacao
) {}