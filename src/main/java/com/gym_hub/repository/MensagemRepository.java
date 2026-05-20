package com.gym_hub.repository;

import com.gym_hub.model.Mensagem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {

    @Query("SELECT m FROM Mensagem m WHERE " +
            "(m.remetente.id = :userId AND m.destinatario.id = :outroId) OR " +
            "(m.remetente.id = :outroId AND m.destinatario.id = :userId) " +
            "ORDER BY m.dataHora ASC")
    List<Mensagem> findConversa(@Param("userId") Long userId, @Param("outroId") Long outroId);

    long countByDestinatarioIdAndLidaFalse(Long destinatarioId);

    @Query("SELECT DISTINCT CASE WHEN m.remetente.id = :userId THEN m.destinatario ELSE m.remetente END " +
            "FROM Mensagem m WHERE m.remetente.id = :userId OR m.destinatario.id = :userId")
    List<com.gym_hub.model.Usuario> findContatosComConversa(@Param("userId") Long userId);
}