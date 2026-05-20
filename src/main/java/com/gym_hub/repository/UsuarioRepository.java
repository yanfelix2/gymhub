package com.gym_hub.repository;

import com.gym_hub.model.TipoUsuario;
import com.gym_hub.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
//        UserDetails findByEmail(String email);
// Mude de UserDetails para Usuario
Optional<Usuario> findByEmail(String email);
        // Para listar apenas quem não é ADMIN
        List<Usuario> findByTipoNot(TipoUsuario tipo);
}
