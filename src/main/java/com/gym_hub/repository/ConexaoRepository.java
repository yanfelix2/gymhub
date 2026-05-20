package com.gym_hub.repository;

import com.gym_hub.model.Conexao;
import com.gym_hub.model.StatusConexao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConexaoRepository extends JpaRepository<Conexao, Long> {
    Optional<Conexao> findByAlunoIdAndStatus(Long alunoId, StatusConexao status);
    List<Conexao> findByPersonalIdAndStatus(Long personalId, StatusConexao status);
    boolean existsByAlunoIdAndPersonalIdAndStatus(Long alunoId, Long personalId, StatusConexao status);
}