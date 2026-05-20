package com.gym_hub.dto;

import java.time.LocalDate;

public record LogTreinoRequestDTO(
        Long treinoId,
        Double peso,
        Integer repeticoes,
        Integer calorias,
        LocalDate data,
        String feedback
) {}