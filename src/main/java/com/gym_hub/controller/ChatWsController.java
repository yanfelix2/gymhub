package com.gym_hub.controller;

import com.gym_hub.dto.ChatMessage;
import com.gym_hub.model.*;
import com.gym_hub.repository.ConexaoRepository;
import com.gym_hub.repository.MensagemRepository;
import com.gym_hub.repository.UsuarioRepository;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;

@Controller
public class ChatWsController {

    private final SimpMessagingTemplate messagingTemplate;
    private final MensagemRepository mensagemRepository;
    private final UsuarioRepository usuarioRepository;
    private final ConexaoRepository conexaoRepository;

    public ChatWsController(SimpMessagingTemplate messagingTemplate,
                            MensagemRepository mensagemRepository,
                            UsuarioRepository usuarioRepository,
                            ConexaoRepository conexaoRepository) {
        this.messagingTemplate = messagingTemplate;
        this.mensagemRepository = mensagemRepository;
        this.usuarioRepository = usuarioRepository;
        this.conexaoRepository = conexaoRepository;
    }

    @MessageMapping("/chat.enviar")
    public void enviarMensagem(@Payload ChatMessage payload, Authentication auth) {
        Usuario remetente    = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        Usuario destinatario = usuarioRepository.findById(payload.getDestinatarioId()).orElseThrow();

        boolean conectados = conexaoRepository.findAll().stream().anyMatch(c ->
                c.getStatus() == StatusConexao.ACEITO &&
                        ((c.getAluno().getId().equals(remetente.getId()) && c.getPersonal().getId().equals(destinatario.getId())) ||
                                (c.getPersonal().getId().equals(remetente.getId()) && c.getAluno().getId().equals(destinatario.getId())))
        );
        if (!conectados) return;

        Mensagem msg = new Mensagem();
        msg.setRemetente(remetente);
        msg.setDestinatario(destinatario);
        msg.setConteudo(payload.getConteudo());
        msg.setDataHora(LocalDateTime.now());
        msg.setLida(false);


        // ... (parte inicial do método igual)
        Mensagem salva = mensagemRepository.save(msg);

        ChatMessage resposta = new ChatMessage();
        resposta.setId(salva.getId());
        resposta.setRemetenteId(remetente.getId());
        resposta.setRemetenteNome(remetente.getNome());
        resposta.setRemetenteFoto(remetente.getFotoPerfil());
        resposta.setDestinatarioId(destinatario.getId());
        resposta.setConteudo(salva.getConteudo());
        resposta.setDataHora(salva.getDataHora());
        resposta.setLida(false);

// ✅ ENVIA PARA O DESTINATÁRIO
        messagingTemplate.convertAndSendToUser(destinatario.getEmail(), "/queue/mensagens", resposta);

// ✅ ENVIA PARA O PRÓPRIO REMETENTE (Isso resolve o problema do F5!)
        messagingTemplate.convertAndSendToUser(remetente.getEmail(), "/queue/mensagens", resposta);
    }

    @MessageMapping("/chat.digitando")
    public void notificarDigitando(@Payload ChatMessage payload, Authentication auth) {
        Usuario remetente    = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        Usuario destinatario = usuarioRepository.findById(payload.getDestinatarioId()).orElseThrow();

        ChatMessage notif = new ChatMessage();
        notif.setRemetenteId(remetente.getId());
        notif.setRemetenteNome(remetente.getNome());
        notif.setDestinatarioId(payload.getDestinatarioId());
        notif.setConteudo("typing");

        // ✅ USA EMAIL do destinatário
        messagingTemplate.convertAndSendToUser(destinatario.getEmail(), "/queue/digitando", notif);
    }
}