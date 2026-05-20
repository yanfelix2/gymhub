package com.gym_hub.repository;

import com.gym_hub.model.Treino;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TreinoRepository extends JpaRepository<Treino, Long> {
    // Permite listar todos os treinos de um aluno específico
    List<Treino> findByAlunoId(Long alunoId);
}