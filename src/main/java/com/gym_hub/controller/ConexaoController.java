package com.gym_hub.controller;

import com.gym_hub.dto.UsuarioResponseDTO;
import com.gym_hub.model.Conexao;
import com.gym_hub.model.StatusConexao;
import com.gym_hub.model.TipoUsuario;
import com.gym_hub.model.Usuario;
import com.gym_hub.repository.ConexaoRepository;
import com.gym_hub.repository.UsuarioRepository;
import com.gym_hub.service.ConexaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/conexoes")
public class ConexaoController {

    private final ConexaoService conexaoService;
    private final UsuarioRepository usuarioRepository;
    private final ConexaoRepository conexaoRepository;

    public ConexaoController(ConexaoService conexaoService, UsuarioRepository usuarioRepository, ConexaoRepository conexaoRepository) {
        this.conexaoService = conexaoService;
        this.usuarioRepository = usuarioRepository;
        this.conexaoRepository = conexaoRepository;
    }

    // ALUNO: Listar personais disponíveis
    @GetMapping("/personais-disponiveis")
    public ResponseEntity<List<UsuarioResponseDTO>> listarPersonais() {
        var personais = usuarioRepository.findAll().stream()
                .filter(u -> u.getTipo() == TipoUsuario.PERSONAL)
                .map(u -> new UsuarioResponseDTO(u.getId(), u.getNome(), u.getEmail(), u.getTipo(), null, null, null, null, u.getCelular(), u.getCref(), u.getFotoPerfil()))
                .toList();
        return ResponseEntity.ok(personais);
    }

    // ALUNO: Enviar pedido
    @PostMapping("/solicitar/{personalId}")
    public ResponseEntity<Void> solicitar(Authentication auth, @PathVariable Long personalId) {
        Usuario aluno = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        conexaoService.solicitarConexao(aluno.getId(), personalId);
        return ResponseEntity.ok().build();
    }

    // PERSONAL: Listar pedidos pendentes
    @GetMapping("/pendentes")
    public ResponseEntity<List<Conexao>> listarPendentes(Authentication auth) {
        Usuario personal = usuarioRepository.findByEmail(auth.getName()).orElseThrow();
        return ResponseEntity.ok(conexaoRepository.findByPersonalIdAndStatus(personal.getId(), StatusConexao.PENDENTE));
    }

    // PERSONAL: Aceitar/Rejeitar
    @PutMapping("/responder/{conexaoId}")
    public ResponseEntity<Void> responder(@PathVariable Long conexaoId, @RequestBody Map<String, String> body) {
        StatusConexao status = StatusConexao.valueOf(body.get("status"));
        conexaoService.responderSolicitacao(conexaoId, status);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/encerrar/{alunoId}")
    public ResponseEntity<Void> encerrarConexao(Authentication auth, @PathVariable Long alunoId) {
        Usuario personal = usuarioRepository.findByEmail(auth.getName()).orElseThrow();

        // Busca a conexão ativa (ACEITA) entre esse personal e o aluno
        Conexao conexao = conexaoRepository.findAll().stream()
                .filter(c -> c.getPersonal().getId().equals(personal.getId()) &&
                        c.getAluno().getId().equals(alunoId) &&
                        c.getStatus() == StatusConexao.ACEITO)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Conexão ativa não encontrada"));

        conexaoRepository.delete(conexao);
        return ResponseEntity.ok().build();
    }
}