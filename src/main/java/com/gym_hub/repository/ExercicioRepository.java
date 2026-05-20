package com.gym_hub.repository;

import com.gym_hub.model.Exercicio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExercicioRepository extends JpaRepository<Exercicio, Long> {
    // Permite listar todos os exercícios dentro de um treino específico
    List<Exercicio> findByTreinoId(Long treinoId);
}