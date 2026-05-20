package com.gym_hub.controller;

import com.gym_hub.dto.LogTreinoRequestDTO;
import com.gym_hub.dto.UsuarioRequestDTO;
import com.gym_hub.dto.UsuarioResponseDTO;
import com.gym_hub.model.LogTreino;
import com.gym_hub.model.Treino;
import com.gym_hub.model.Usuario;
import com.gym_hub.repository.LogTreinoRepository;
import com.gym_hub.repository.TreinoRepository;
import com.gym_hub.repository.UsuarioRepository;
import com.gym_hub.service.OpenAiService;
import com.gym_hub.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/aluno")
public class AlunoController {


    private final UsuarioRepository usuarioRepository; // Retirar e aplicar boas praticas
    private final UsuarioService usuarioService;
    private final TreinoRepository treinoRepository; // Retirar e aplicar boas praticas
    private final LogTreinoRepository logTreinoRepository; // Retirar e aplicar boas praticas
    private final OpenAiService openAiService; //

    public AlunoController(UsuarioRepository usuarioRepository, UsuarioService usuarioService, TreinoRepository treinoRepository, LogTreinoRepository logTreinoRepository, OpenAiService openAiService) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.treinoRepository = treinoRepository;
        this.logTreinoRepository = logTreinoRepository;
        this.openAiService = openAiService;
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

    @GetMapping("/meus-treinos")
    public ResponseEntity<List<Treino>> listarMeusTreinos(Authentication authentication) {
        String email = authentication.getName();
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        // Busca direto pelo ID do aluno logado (Muito mais seguro!)
        List<Treino> treinos = treinoRepository.findByAlunoId(usuario.getId());
        return ResponseEntity.ok(treinos);
    }

    @GetMapping("/ia-sugestao")
    public ResponseEntity<Map<String, String>> pedirSugestaoIA(Authentication authentication) {
        String email = authentication.getName();
        Usuario aluno = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        // Agora o método existe no repository corrigido
        List<LogTreino> historico = logTreinoRepository.findTop5ByAlunoOrderByDataDesc(aluno);

        // O nome do método agora bate com o Service
        String sugestao = openAiService.gerarDicaPersonalizada(aluno, historico);

        return ResponseEntity.ok(Map.of("sugestao", sugestao));
    }

    // Adicione este método dentro do seu AlunoController

    @PostMapping("/log-treino")
    public ResponseEntity<Void> salvarCheckin(Authentication authentication, @RequestBody LogTreinoRequestDTO dto) {
        String email = authentication.getName();
        Usuario aluno = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        Treino treino = treinoRepository.findById(dto.treinoId())
                .orElseThrow(() -> new RuntimeException("Treino não encontrado"));

        LogTreino log = new LogTreino();
        log.setAluno(aluno);
        log.setTreino(treino);
        log.setData(dto.data() != null ? dto.data() : LocalDate.now());
        log.setPesoUtilizado(dto.peso());
        log.setRepeticoesFeitas(dto.repeticoes());
        log.setCaloriasGastas(dto.calorias() != null ? dto.calorias() : 0);
        log.setFeedbackAluno(dto.feedback());


        logTreinoRepository.save(log);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/agenda-semanal")
    public ResponseEntity<Map<String, Treino>> buscarAgenda(Authentication authentication) {
        String email = authentication.getName();
        Usuario aluno = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        List<Treino> treinos = treinoRepository.findByAlunoId(aluno.getId());

        Map<String, Treino> agenda = new HashMap<>();

        for (Treino t : treinos) {
            // CORREÇÃO: Verifica se o diaSemana não é nulo antes de dar toUpperCase()
            if (t.getDiaSemana() != null) {
                agenda.put(t.getDiaSemana().toUpperCase(), t);
            }
        }

        return ResponseEntity.ok(agenda);
    }

    @GetMapping("/agenda-hoje")
    public ResponseEntity<List<Map<String, Object>>> buscarAgendaCompleta(
            Authentication authentication,
            @RequestParam(required = false) String data) { // <-- NOVO: Recebe a data opcionalmente

        String email = authentication.getName();
        Usuario aluno = usuarioRepository.findByEmail(email).orElseThrow();

        // NOVO: Se a data vier vazia, usa Hoje. Se vier preenchida, usa a data escolhida.
        LocalDate dataBusca = (data != null && !data.isEmpty()) ? LocalDate.parse(data) : LocalDate.now();

        List<Treino> treinos = treinoRepository.findByAlunoId(aluno.getId());

        // NOVO: Agora filtra os logs usando a "dataBusca" em vez de travar no LocalDate.now()
        List<LogTreino> logsDoDia = logTreinoRepository.findAll().stream()
                .filter(l -> l.getAluno().getId().equals(aluno.getId()) && l.getData().equals(dataBusca))
                .toList();

        List<Map<String, Object>> agenda = treinos.stream().map(t -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", t.getId());
            map.put("nome", t.getNome());
            map.put("diaSemana", t.getDiaSemana());
            map.put("exercicios", t.getExercicios());
            map.put("concluido", logsDoDia.stream().anyMatch(l -> l.getTreino().getId().equals(t.getId())));
            return map;
        }).toList();

        return ResponseEntity.ok(agenda);
    }

    @PostMapping("/ia-chat")
    public ResponseEntity<Map<String, String>> conversarComIA(Authentication authentication, @RequestBody Map<String, String> payload) {
        String mensagemAluno = payload.get("mensagem");

        // Chama o seu service passando a mensagem livre do aluno
        String resposta = openAiService.responderChatLivre(mensagemAluno);

        return ResponseEntity.ok(Map.of("resposta", resposta));
    }


    // Adicione este método dentro do seu AlunoController
    @DeleteMapping("/log-treino/{treinoId}")
    public ResponseEntity<Void> cancelarConclusaoTreino(Authentication authentication, @PathVariable Long treinoId) {
        String email = authentication.getName();
        Usuario aluno = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        // Busca o log de treino desse aluno para esse treino específico na data de HOJE
        // (ou você pode buscar o último registro, dependendo da sua preferência)
        List<LogTreino> logs = logTreinoRepository.findAll().stream()
                .filter(l -> l.getAluno().getId().equals(aluno.getId()) &&
                        l.getTreino().getId().equals(treinoId) &&
                        l.getData().equals(LocalDate.now()))
                .toList();

        if (!logs.isEmpty()) {
            logTreinoRepository.deleteAll(logs);
        }

        return ResponseEntity.ok().build();
    }

}
