package com.gym_hub.config;

import com.gym_hub.model.TipoUsuario;
import com.gym_hub.model.Usuario;
import com.gym_hub.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
//@DependsOn("flywayInitializer")
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public void run(String... args) throws Exception {
        // Verifica se já existe um ADMIN no banco
        if (usuarioRepository.count() == 0) {
            Usuario admin = new Usuario();
            admin.setNome("Admin Academia");
            admin.setEmail("admin@academia.com");
            admin.setSenha(passwordEncoder.encode("admin123")); // Senha padrão
            admin.setTipo(TipoUsuario.ADMIN);

            usuarioRepository.save(admin);
            System.out.println(">>> Usuário ADMIN criado com sucesso (admin@academia.com / admin123)");
        }
    }





}
