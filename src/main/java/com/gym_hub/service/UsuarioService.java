package com.gym_hub.service;

import com.gym_hub.dto.UsuarioRequestDTO;
import com.gym_hub.dto.UsuarioResponseDTO;
import com.gym_hub.model.TipoUsuario;
import com.gym_hub.model.Usuario;
import com.gym_hub.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder; // Para o JWT depois



    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // No método cadastrar de UsuarioService.java
    @Transactional
    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {
        Usuario novoUsuario = new Usuario();
        novoUsuario.setNome(dto.nome());
        novoUsuario.setEmail(dto.email());
        novoUsuario.setSenha(passwordEncoder.encode(dto.senha()));
        novoUsuario.setTipo(dto.tipo());

        // Mapeando os novos campos
        novoUsuario.setDataNascimento(dto.dataNascimento());
        novoUsuario.setPeso(dto.peso());
        novoUsuario.setAltura(dto.altura());
        novoUsuario.setCondicoesSaude(dto.condicoesSaude());
        novoUsuario.setCelular(dto.celular());
        novoUsuario.setCref(dto.cref());

        Usuario salvo = usuarioRepository.save(novoUsuario);


        return new UsuarioResponseDTO(salvo.getId(), salvo.getNome(), salvo.getEmail(), salvo.getTipo(), salvo.getDataNascimento(), salvo.getPeso(), salvo.getAltura(), salvo.getCondicoesSaude(), salvo.getCelular(), salvo.getCref(), salvo.getFotoPerfil());
    }



    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findByTipoNot(TipoUsuario.ADMIN).stream()
                .map(u -> new UsuarioResponseDTO(u.getId(), u.getNome(), u.getEmail(), u.getTipo(), u.getDataNascimento(), u.getPeso(), u.getAltura(), u.getCondicoesSaude(), u.getCelular(), u.getCref(), u.getFotoPerfil()))
                .toList();
    }


    @Transactional
    public UsuarioResponseDTO atualizar(Long id, UsuarioRequestDTO dto) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());

        // ATUALIZAÇÃO DOS NOVOS CAMPOS
        usuario.setDataNascimento(dto.dataNascimento());
        usuario.setPeso(dto.peso());
        usuario.setAltura(dto.altura());
        usuario.setCelular(dto.celular());
        usuario.setCondicoesSaude(dto.condicoesSaude());
        usuario.setCref(dto.cref());
        usuario.setFotoPerfil(dto.fotoPerfil());

        if (dto.senha() != null && !dto.senha().isEmpty()) {
            usuario.setSenha(passwordEncoder.encode(dto.senha()));
        }

        usuarioRepository.save(usuario); // Garante que salvou

        // Retorna o DTO com os dados atualizados (certifique-se que o DTO tenha esses campos)
        return new UsuarioResponseDTO(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getTipo(), usuario.getDataNascimento(), usuario.getPeso(), usuario.getAltura(), usuario.getCondicoesSaude(), usuario.getCelular(), usuario.getCref(), usuario.getFotoPerfil());
    }

    @Transactional
    public void excluir(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        // Se for Aluno, precisamos limpar as mensalidades dele antes de excluir o usuário


        usuarioRepository.delete(usuario);
    }

    public Usuario buscarEntidadePorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }




}