package com.gym_hub.repository;

import com.gym_hub.model.LogTreino;
import com.gym_hub.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LogTreinoRepository extends JpaRepository<LogTreino, Long> {

    // O Spring gera a Query automaticamente baseada no nome do método
    List<LogTreino> findTop5ByAlunoOrderByDataDesc(Usuario aluno);
    List<LogTreino> findByTreinoId(Long treinoId);
}