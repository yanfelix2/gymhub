package com.gym_hub.security;

import com.gym_hub.model.Usuario;
import com.gym_hub.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    public SecurityFilter(TokenService tokenService, UsuarioRepository usuarioRepository) {
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
    }

//    @Override
//    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
//        var token = this.recoverToken(request);
//
//        if (token != null) {
//            var login = tokenService.validarToken(token);
//
//            // Verificamos se o token não retornou vazio (inválido)
//            if (!login.isEmpty()) {
//                UserDetails usuario = usuarioRepository.findByEmail(login);
//
//                if (usuario != null) {
//                    var authentication = new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
//                    SecurityContextHolder.getContext().setAuthentication(authentication);
//                }
//            }
//        }
//        // Se não houver token ou for inválido, o filtro continua e a SecurityConfig vai barrar no authenticated()
//        filterChain.doFilter(request, response);
//    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        var token = this.recoverToken(request);




        if (token != null) {
            var login = tokenService.validarToken(token);


            if (!login.isEmpty()) {
                // Buscamos o usuário usando o Optional
                var usuarioOpt = usuarioRepository.findByEmail(login);



                if (usuarioOpt.isPresent()) {
                    Usuario usuario = usuarioOpt.get(); // Pega a entidade real

                    System.out.println(">>> Debug Segurança: Usuário carregado: " + usuario.getEmail());
                    System.out.println(">>> Debug Segurança: Tipo retornado no banco: " + usuario.getTipo());
                    System.out.println(">>> Debug Segurança: Autoridades detectadas: " + usuario.getAuthorities());

                    // Agora o Spring Security usará a implementação real de getAuthorities()
                    var authentication = new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }
        filterChain.doFilter(request, response);
    }

    private String recoverToken(HttpServletRequest request) {
        var authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        return authHeader.replace("Bearer ", "");
    }
}