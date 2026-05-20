package com.gym_hub.controller;

import com.gym_hub.dto.UsuarioRequestDTO;
import com.gym_hub.dto.UsuarioResponseDTO;
import com.gym_hub.model.Usuario;
import com.gym_hub.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    // Depois vamos colocar @PreAuthorize("hasRole('ADMIN')") aqui
    public ResponseEntity<UsuarioResponseDTO> criar(@RequestBody UsuarioRequestDTO dto) {
        var response = usuarioService.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listar() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    // NOVO: Método para salvar as edições do Modal
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> atualizar(@PathVariable Long id, @RequestBody UsuarioRequestDTO dto) {
        var response = usuarioService.atualizar(id, dto);
        return ResponseEntity.ok(response);
    }

    // NOVO: Método para excluir usuário
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        usuarioService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(@PathVariable Long id) {
        // Chamando o método que já existe no seu Service
        Usuario usuario = usuarioService.buscarEntidadePorId(id);

        // Convertendo para o DTO de resposta (o mesmo que você usa no listarTodos)
        UsuarioResponseDTO response = new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTipo(),
                usuario.getDataNascimento(),
                usuario.getPeso(),
                usuario.getAltura(),
                usuario.getCondicoesSaude(),
                usuario.getCelular(),
                usuario.getCref(),
                usuario.getFotoPerfil()
        );

        return ResponseEntity.ok(response);
    }
}