package com.gym_hub.service;

import com.gym_hub.model.Conexao;
import com.gym_hub.model.StatusConexao;
import com.gym_hub.model.Usuario;
import com.gym_hub.repository.ConexaoRepository;
import com.gym_hub.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConexaoService {

    private final ConexaoRepository conexaoRepository;
    private final UsuarioRepository usuarioRepository;

    public ConexaoService(ConexaoRepository conexaoRepository, UsuarioRepository usuarioRepository) {
        this.conexaoRepository = conexaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public void solicitarConexao(Long alunoId, Long personalId) {
        // Regra 1: Aluno não pode ter dois personais ativos
        if (conexaoRepository.findByAlunoIdAndStatus(alunoId, StatusConexao.ACEITO).isPresent()) {
            throw new RuntimeException("Você já possui um personal vinculado.");
        }

        // Regra 2: Não duplicar pedido pendente
        if (conexaoRepository.existsByAlunoIdAndPersonalIdAndStatus(alunoId, personalId, StatusConexao.PENDENTE)) {
            throw new RuntimeException("Solicitação já enviada e aguardando resposta.");
        }

        Usuario aluno = usuarioRepository.findById(alunoId).orElseThrow();
        Usuario personal = usuarioRepository.findById(personalId).orElseThrow();

        Conexao conexao = new Conexao();
        conexao.setAluno(aluno);
        conexao.setPersonal(personal);
        conexao.setStatus(StatusConexao.PENDENTE);

        conexaoRepository.save(conexao);
    }

    @Transactional
    public void responderSolicitacao(Long conexaoId, StatusConexao novoStatus) {
        Conexao conexao = conexaoRepository.findById(conexaoId).orElseThrow();
        conexao.setStatus(novoStatus);
        conexaoRepository.save(conexao);
    }
}