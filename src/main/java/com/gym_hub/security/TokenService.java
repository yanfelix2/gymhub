package com.gym_hub.security; // Ajuste para o seu pacote de security

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.gym_hub.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class TokenService {

    @Value("${api.security.token.secret}")
    private String secret;

    public String gerarToken(Usuario usuario) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.create()
                    .withIssuer("gym-hub-api")
                    .withSubject(usuario.getEmail())
                    .withClaim("role", usuario.getTipo().name())
                    .withExpiresAt(genExpirationDate())
                    .sign(algorithm);
        } catch (JWTCreationException exception) {
            throw new RuntimeException("Erro ao gerar token", exception);
        }
    }

//    // No TokenService.java, dentro do método gerarToken:
//    public String gerarToken(Usuario usuario) {
//        try {
//            Algorithm algorithm = Algorithm.HMAC256(secret);
//            return JWT.create()
//                    .withIssuer("gym-hub-api")
//                    .withSubject(usuario.getEmail())
//                    // Aqui mandamos sem o ROLE_ pois o getAuthorities já trata ou mandamos com,
//                    // mas para padronizar com seu SecurityConfig, vamos mandar com:
//                    .withClaim("role", "ROLE_" + usuario.getTipo().name())
//                    .withExpiresAt(genExpirationDate())
//                    .sign(algorithm);
//        } catch (JWTCreationException exception) {
//            throw new RuntimeException("Erro ao gerar token", exception);
//        }
//    }

    public String validarToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.require(algorithm)
                    .withIssuer("gym-hub-api")
                    .build()
                    .verify(token)
                    .getSubject();
        } catch (JWTVerificationException exception) {
            return "";
        }
    }

    private Instant genExpirationDate() {
        return LocalDateTime.now().plusHours(2).toInstant(ZoneOffset.of("-03:00"));
    }
}