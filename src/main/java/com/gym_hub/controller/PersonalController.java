package com.gym_hub.controller;

import com.gym_hub.dto.TreinoRequestDTO;
import com.gym_hub.dto.UsuarioRequestDTO;
import com.gym_hub.dto.UsuarioResponseDTO;
import com.gym_hub.model.*;
import com.gym_hub.repository.ConexaoRepository;
import com.gym_hub.repository.LogTreinoRepository;
import com.gym_hub.repository.UsuarioRepository;
import com.gym_hub.service.TreinoService;
import com.gym_hub.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/personal")
public class PersonalController {

    private final TreinoService treinoService;
    private final LogTreinoRepository logTreinoRepository; // Retirar e aplicar boas praticas
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final ConexaoRepository conexaoRepository;

    public PersonalController(TreinoService treinoService, LogTreinoRepository logTreinoRepository, UsuarioRepository usuarioRepository, UsuarioService usuarioService, ConexaoRepository conexaoRepository) {
        this.treinoService = treinoService;
        this.logTreinoRepository = logTreinoRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.conexaoRepository = conexaoRepository;
    }

    @PostMapping("/treinos")
    public ResponseEntity<Void> criarTreino(@RequestBody TreinoRequestDTO dto) {
        treinoService.criarTreino(dto);
        return ResponseEntity.ok().build();
    }

//    @GetMapping("/treinos/{alunoId}")
//    public ResponseEntity<List<Treino>> listarTreinosDoAluno(@PathVariable Long alunoId) {
//        return ResponseEntity.ok(treinoService.buscarTreinosPorAluno(alunoId));
//    }

//    @GetMapping("/treinos/{alunoId}")
//    public ResponseEntity<List<Map<String, Object>>> listarTreinosDoAluno(@PathVariable Long alunoId) {
//        List<Treino> treinos = treinoService.buscarTreinosPorAluno(alunoId);
//
//        // Puxa os logs do aluno de HOJE
//        List<LogTreino> logsHoje = logTreinoRepository.findAll().stream()
//                .filter(l -> l.getAluno().getId().equals(alunoId) && l.getData().equals(LocalDate.now()))
//                .toList();
//
//        // Monta a resposta com a flag "concluido"
//        List<Map<String, Object>> resposta = treinos.stream().map(t -> {
//            Map<String, Object> map = new HashMap<>();
//            map.put("id", t.getId());
//            map.put("nome", t.getNome());
//            map.put("diaSemana", t.getDiaSemana());
//            map.put("exercicios", t.getExercicios());
//            map.put("concluido", logsHoje.stream().anyMatch(l -> l.getTreino().getId().equals(t.getId())));
//            return map;
//        }).toList();
//
//        return ResponseEntity.ok(resposta);
//    }

    @GetMapping("/treinos/{alunoId}")
    public ResponseEntity<List<Map<String, Object>>> listarTreinosDoAluno(
            @PathVariable Long alunoId,
            @RequestParam(required = false) String data) { // <-- NOVO: Parâmetro opcional

        List<Treino> treinos = treinoService.buscarTreinosPorAluno(alunoId);

        // Se a data não for enviada, usa a data de hoje para o check-in
        LocalDate dataBusca = (data != null && !data.isEmpty()) ? LocalDate.parse(data) : LocalDate.now();

        // Filtra os logs do aluno pela data específica
        List<LogTreino> logsDaData = logTreinoRepository.findAll().stream()
                .filter(l -> l.getAluno().getId().equals(alunoId) && l.getData().equals(dataBusca))
                .toList();

        List<Map<String, Object>> resposta = treinos.stream().map(t -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", t.getId());
            map.put("nome", t.getNome());
            map.put("diaSemana", t.getDiaSemana());
            map.put("exercicios", t.getExercicios());

            // Busca se esse treino específico foi concluído na data selecionada
            var logOpcional = logsDaData.stream()
                    .filter(l -> l.getTreino().getId().equals(t.getId()))
                    .findFirst();

            map.put("concluido", logOpcional.isPresent());

            // Se concluído, envia os dados do feedback
            if (logOpcional.isPresent()) {
                LogTreino log = logOpcional.get();
                map.put("feedback", log.getFeedbackAluno());
                map.put("pesoUtilizado", log.getPesoUtilizado());
                map.put("repeticoesFeitas", log.getRepeticoesFeitas());
                map.put("dataConclusao", log.getData());
            }

            return map;
        }).toList();

        return ResponseEntity.ok(resposta);
    }

    @PutMapping("/treinos/{treinoId}")
    public ResponseEntity<Void> atualizarTreino(@PathVariable Long treinoId, @RequestBody TreinoRequestDTO dto) {
        treinoService.atualizarTreino(treinoId, dto);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/treinos/{treinoId}")
    public ResponseEntity<Void> deletarTreino(@PathVariable Long treinoId) {
        treinoService.deletarTreino(treinoId);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/treinos/detalhe/{treinoId}")
    public ResponseEntity<Treino> buscarTreino(@PathVariable Long treinoId) {
        return ResponseEntity.ok(treinoService.buscarTreinoPorId(treinoId));
    }

    @GetMapping("/perfil")
    public ResponseEntity<UsuarioResponseDTO> buscarMeuPerfil(Authentication authentication) {
        String email = authentication.getName();
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        return ResponseEntity.ok(new UsuarioResponseDTO(
                usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getTipo(),
                usuario.getDataNascimento(), usuario.getPeso(), usuario.getAltura(),
                usuario.getCondicoesSaude(), usuario.getCelular(), usuario.getCref(),
                usuario.getFotoPerfil()
        ));
    }

    @PutMapping("/perfil")
    public ResponseEntity<UsuarioResponseDTO> atualizarMeuPerfil(Authentication authentication, @RequestBody UsuarioRequestDTO dto) {
        String email = authentication.getName();
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        return ResponseEntity.ok(usuarioService.atualizar(usuario.getId(), dto));
    }

    // No PersonalController.java
    @GetMapping("/meus-alunos")
    public ResponseEntity<List<UsuarioResponseDTO>> listarMeusAlunosVinculados(Authentication authentication) {
        String email = authentication.getName();
        Usuario personal = usuarioRepository.findByEmail(email).orElseThrow();

        // Busca na tabela de conexões apenas quem o personal aceitou
        List<Conexao> vinculos = conexaoRepository.findByPersonalIdAndStatus(personal.getId(), StatusConexao.ACEITO);

        List<UsuarioResponseDTO> alunos = vinculos.stream()
                .map(v -> {
                    Usuario a = v.getAluno();
                    return new UsuarioResponseDTO(a.getId(), a.getNome(), a.getEmail(), a.getTipo(), a.getDataNascimento(), a.getPeso(), a.getAltura(), a.getCondicoesSaude(), a.getCelular(), a.getCref(), a.getFotoPerfil());
                }).toList();

        return ResponseEntity.ok(alunos);
    }
}