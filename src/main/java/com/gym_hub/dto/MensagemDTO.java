package com.gym_hub.dto;

import java.time.LocalDateTime;

public record MensagemDTO(
        Long id,
        Long remetenteId,
        String remetenteNome,
        String remetenteFoto,
        String conteudo,
        LocalDateTime dataHora,
        Boolean lida
) {}