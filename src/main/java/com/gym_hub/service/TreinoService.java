package com.gym_hub.service;

import com.gym_hub.dto.TreinoRequestDTO;
import com.gym_hub.model.Exercicio;
import com.gym_hub.model.LogTreino;
import com.gym_hub.model.Treino;
import com.gym_hub.repository.ExercicioRepository;
import com.gym_hub.repository.LogTreinoRepository;
import com.gym_hub.repository.TreinoRepository;
import com.gym_hub.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TreinoService {

    private final TreinoRepository treinoRepository;
    private final ExercicioRepository exercicioRepository;
    private final UsuarioRepository usuarioRepository;
    private final LogTreinoRepository logTreinoRepository;

    public TreinoService(TreinoRepository treinoRepository, ExercicioRepository exercicioRepository, UsuarioRepository usuarioRepository, LogTreinoRepository logTreinoRepository) {
        this.treinoRepository = treinoRepository;
        this.exercicioRepository = exercicioRepository;
        this.usuarioRepository = usuarioRepository;
        this.logTreinoRepository = logTreinoRepository;
    }

    @Transactional
    public void criarTreino(TreinoRequestDTO dto) {
        var aluno = usuarioRepository.findById(dto.alunoId())
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        Treino treino = new Treino();
        treino.setNome(dto.nomeTreino());
        treino.setAluno(aluno);
        treino.setDiaSemana(dto.diaSemana()); // Salvando o dia da semana
        treino = treinoRepository.save(treino);

        for (var exDto : dto.exercicios()) {
            Exercicio exercicio = new Exercicio();
            exercicio.setNome(exDto.nome());
            exercicio.setSeries(exDto.series());
            exercicio.setRepeticoes(exDto.repeticoes());
            exercicio.setCarga(exDto.carga());
            exercicio.setObservacao(exDto.observacao());
            exercicio.setTreino(treino);
            exercicioRepository.save(exercicio);
        }
    }
    public List<Treino> buscarTreinosPorAluno(Long alunoId) {
        return treinoRepository.findByAlunoId(alunoId);
    }

//    @Transactional
//    public void deletarTreino(Long treinoId) {
//        // O cascade = CascadeType.ALL que colocamos na entidade Treino
//        // já cuida de deletar os exercícios automaticamente ao deletar o treino
//        treinoRepository.deleteById(treinoId);
//    }

    @Transactional
    public void deletarTreino(Long treinoId) {
        // --- MUDANÇA AQUI: Busca e deleta todos os check-ins vinculados antes de deletar o treino ---
        List<LogTreino> logs = logTreinoRepository.findByTreinoId(treinoId);
        logTreinoRepository.deleteAll(logs);

        // O cascade = CascadeType.ALL na entidade Treino já cuida de deletar os exercícios
        // Agora podemos deletar o treino em paz sem o banco dar erro de Foreign Key!
        treinoRepository.deleteById(treinoId);
    }

    public Treino buscarTreinoPorId(Long treinoId) {
        return treinoRepository.findById(treinoId)
                .orElseThrow(() -> new RuntimeException("Treino não encontrado"));
    }

    @Transactional
    public void atualizarTreino(Long treinoId, TreinoRequestDTO dto) {
        Treino treino = treinoRepository.findById(treinoId)
                .orElseThrow(() -> new RuntimeException("Treino não encontrado"));

        treino.setNome(dto.nomeTreino());
        treino.setDiaSemana(dto.diaSemana()); // Atualizando o dia da semana

        treino.getExercicios().clear();
        for (var exDto : dto.exercicios()) {
            Exercicio ex = new Exercicio();
            ex.setNome(exDto.nome());
            ex.setSeries(exDto.series());
            ex.setRepeticoes(exDto.repeticoes());
            ex.setCarga(exDto.carga());
            ex.setObservacao(exDto.observacao());
            ex.setTreino(treino);
            treino.getExercicios().add(ex);
        }
        treinoRepository.save(treino);
    }
}