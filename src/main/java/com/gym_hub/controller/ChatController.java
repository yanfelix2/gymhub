package com.gym_hub.controller;

import com.gym_hub.dto.MensagemDTO;
import com.gym_hub.dto.UsuarioResponseDTO;
import com.gym_hub.model.*;
import com.gym_hub.repository.ConexaoRepository;
import com.gym_hub.repository.MensagemRepository;
import com.gym_hub.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final MensagemRepository mensagemRepository;
    private final UsuarioRepository usuarioRepository;
    private final ConexaoRepository conexaoRepository;

    public ChatController(MensagemRepository mensagemRepository,
                          UsuarioRepository usuarioRepository,
                          ConexaoRepository conexaoRepository) {
        this.mensagemRepository = mensagemRepository;
        this.usuarioRepository = usuarioRepository;
        this.conexaoRepository = conexaoRepository;
    }

    @PostMapping("/enviar/{destinatarioId}")
    public ResponseEntity<MensagemDTO> enviar(Authentication auth,
                                              @PathVariable Long destinatarioId,
                                              @RequestBody Map<String, String> body) {
        Usuario remetente = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        Usuario destinatario = usuarioRepository.findById(destinatarioId).orElseThrow();

        boolean conectados = conexaoRepository.findAll().stream().anyMatch(c ->
                c.getStatus() == StatusConexao.ACEITO &&
                        ((c.getAluno().getId().equals(remetente.getId()) && c.getPersonal().getId().equals(destinatarioId)) ||
                                (c.getPersonal().getId().equals(remetente.getId()) && c.getAluno().getId().equals(destinatarioId)))
        );

        if (!conectados) return ResponseEntity.status(403).build();

        Mensagem msg = new Mensagem();
        msg.setRemetente(remetente);
        msg.setDestinatario(destinatario);
        msg.setConteudo(body.get("conteudo"));
        msg.setDataHora(LocalDateTime.now());
        msg.setLida(false);

        return ResponseEntity.ok(toDTO(mensagemRepository.save(msg)));
    }

    @GetMapping("/conversa/{outroId}")
    public ResponseEntity<List<MensagemDTO>> conversa(Authentication auth, @PathVariable Long outroId) {
        Usuario user = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        List<Mensagem> msgs = mensagemRepository.findConversa(user.getId(), outroId);

        msgs.stream()
                .filter(m -> m.getDestinatario().getId().equals(user.getId()) && !m.getLida())
                .forEach(m -> { m.setLida(true); mensagemRepository.save(m); });

        return ResponseEntity.ok(msgs.stream().map(this::toDTO).toList());
    }

    @GetMapping("/nao-lidas")
    public ResponseEntity<Map<String, Long>> naoLidas(Authentication auth) {
        Usuario user = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        long count = mensagemRepository.countByDestinatarioIdAndLidaFalse(user.getId());
        return ResponseEntity.ok(Map.of("total", count));
    }

    @GetMapping("/contatos")
    public ResponseEntity<List<UsuarioResponseDTO>> contatos(Authentication auth) {
        Usuario user = usuarioRepository.findByEmail(auth.getName()).orElseThrow();

        // Retorna todos os usuários conectados (aluno → seus personais / personal → seus alunos)
        List<Conexao> conexoes = conexaoRepository.findAll().stream()
                .filter(c -> c.getStatus() == StatusConexao.ACEITO &&
                        (c.getAluno().getId().equals(user.getId()) || c.getPersonal().getId().equals(user.getId())))
                .toList();

        List<UsuarioResponseDTO> contatos = conexoes.stream().map(c -> {
            Usuario outro = c.getAluno().getId().equals(user.getId()) ? c.getPersonal() : c.getAluno();
            return new UsuarioResponseDTO(outro.getId(), outro.getNome(), outro.getEmail(),
                    outro.getTipo(), outro.getDataNascimento(), outro.getPeso(), outro.getAltura(),
                    outro.getCondicoesSaude(), outro.getCelular(), outro.getCref(), outro.getFotoPerfil());
        }).toList();

        return ResponseEntity.ok(contatos);
    }

    private MensagemDTO toDTO(Mensagem m) {
        return new MensagemDTO(m.getId(), m.getRemetente().getId(), m.getRemetente().getNome(),
                m.getRemetente().getFotoPerfil(), m.getConteudo(), m.getDataHora(), m.getLida());
    }
}