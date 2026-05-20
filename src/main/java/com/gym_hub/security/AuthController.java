package com.gym_hub.security; // Ou o seu pacote de controllers

import com.gym_hub.dto.LoginRequestDTO;
import com.gym_hub.dto.LoginResponseDTO;
import com.gym_hub.model.Usuario;
import com.gym_hub.security.TokenService; // IMPORTANDO A SUA CLASSE, NÃO A DO SPRING
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public AuthController(AuthenticationManager authenticationManager, TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity login(@RequestBody LoginRequestDTO data) {
        // Cria o objeto de autenticação que o Spring entende
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.email(), data.senha());

        // O Manager vai no banco (via UserDetailsService) conferir a senha
        var auth = this.authenticationManager.authenticate(usernamePassword);

        // Gera o token para o usuário autenticado
        var token = tokenService.gerarToken((Usuario) auth.getPrincipal());

        return ResponseEntity.ok(new LoginResponseDTO(token));
    }
}