//package com.gym_hub.config;
//
//import com.gym_hub.security.SecurityFilter;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//
//@Configuration
//@EnableWebSecurity
//@EnableMethodSecurity // Permite usar @PreAuthorize se você quiser depois
//public class SecurityConfig {
//
//    private final SecurityFilter securityFilter;
//
//    public SecurityConfig(SecurityFilter securityFilter) {
//        this.securityFilter = securityFilter;
//    }
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        return http
//                .csrf(csrf -> csrf.disable())
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .authorizeHttpRequests(authorize -> authorize
//                        // 1. LIBERA AS PÁGINAS (VIEW)
//                        // Adicionei "/" e "/admin/dashboard" aqui
//                        .requestMatchers(HttpMethod.GET, "/", "/login", "/dashboard-aluno", "/dashboard-personal", "/usuarios/novo", "/admin/dashboard").permitAll()
//                        .requestMatchers("/css/**", "/js/**", "/favicon.ico").permitAll()
//                        // Dentro do authorizeHttpRequests
//                        .requestMatchers(HttpMethod.POST, "/pagamentos/webhook").permitAll()
//
//                        // 2. AUTH API
//                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
//
//                        // 3. BLOQUEIO DAS APIs (DADOS)
//                        // 3. BLOQUEIO DAS APIs (DADOS)
//                        .requestMatchers(HttpMethod.POST, "/usuarios").hasAnyAuthority("ROLE_ADMIN")
//                        .requestMatchers(HttpMethod.GET, "/usuarios").hasAnyAuthority("ROLE_ADMIN")
//                        .requestMatchers(HttpMethod.PUT, "/usuarios/**").hasAnyAuthority("ROLE_ADMIN")
//                        .requestMatchers(HttpMethod.DELETE, "/usuarios/**").hasAnyAuthority("ROLE_ADMIN")
//
//                        .requestMatchers("/api/aluno/**").hasAnyAuthority("ROLE_ALUNO", "ROLE_ADMIN")
//                        .requestMatchers("/api/personal/**").hasAnyAuthority("ROLE_PERSONAL", "ROLE_ADMIN")
//                        .requestMatchers(HttpMethod.POST, "/pagamentos/**").hasAnyAuthority("ROLE_ALUNO", "ROLE_ADMIN")
//
//                        .anyRequest().authenticated()
//                )
//                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
//                .build();
//    }
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//
//    @Bean
//    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
//        return authenticationConfiguration.getAuthenticationManager();
//    }
//}

package com.gym_hub.config;

import com.gym_hub.security.SecurityFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final SecurityFilter securityFilter;

    public SecurityConfig(SecurityFilter securityFilter) {
        this.securityFilter = securityFilter;
    }

//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        return http
//                .csrf(csrf -> csrf.disable())
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .authorizeHttpRequests(authorize -> authorize
//                        // 1. LIBERA AS PÁGINAS (VIEW)
//                        // PermitAll aqui apenas para carregar o arquivo HTML no navegador
//                        .requestMatchers(HttpMethod.GET, "/", "/login", "/dashboard-aluno", "/dashboard-personal", "/usuarios/novo", "/admin/dashboard").permitAll()
//                        .requestMatchers("/css/**", "/js/**", "/favicon.ico").permitAll()
//
//                        // 2. ENDPOINTS PÚBLICOS (AUTH E WEBHOOK)
//                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
//                        .requestMatchers(HttpMethod.POST, "/pagamentos/webhook").permitAll()
//
//                        // 3. BLOQUEIO DAS APIs (DADOS RÍGIDOS)
//
//                        // ADMIN: Só ele gerencia usuários. Ele NÃO acessa /api/aluno.
//                        .requestMatchers("/usuarios/**").hasAuthority("ROLE_ADMIN")
//                        .requestMatchers("/admin/dashboard").hasAuthority("ROLE_ADMIN")
//
//                        // ALUNO: Só ele acessa as mensalidades dele.
//                        .requestMatchers("/api/aluno/**").hasAuthority("ROLE_ALUNO")
//
//
//                        // PERSONAL: Só ele acessa a área de treino.
//                        .requestMatchers("/api/personal/**").hasAuthority("ROLE_PERSONAL")
//
//                        // PAGAMENTOS: Só alunos podem iniciar pagamentos.
//                        .requestMatchers(HttpMethod.POST, "/pagamentos/**").hasAuthority("ROLE_ALUNO")
//
//                        .anyRequest().authenticated()
//                )
//                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
//                .build();
//    }

//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        return http
//                .csrf(csrf -> csrf.disable())
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .authorizeHttpRequests(authorize -> authorize
//                        // 1. PUBLICO: Tudo que não precisa de login (Login, CSS, Home, Webhook)
//                        .requestMatchers("/css/**", "/js/**", "/favicon.ico", "/", "/login", "/usuarios/novo", "/auth/login", "/pagamentos/webhook").permitAll()
//
//                        // 2. ADMIN: Acesso exclusivo ao Dashboard e gerenciamento de usuários
//                        .requestMatchers("/admin/dashboard").hasAuthority("ROLE_ADMIN")
//                        .requestMatchers("/usuarios/**").hasAuthority("ROLE_ADMIN")
//
//                        // 3. ALUNO: Acesso exclusivo às suas rotas
//                        .requestMatchers("/api/aluno/**").hasAuthority("ROLE_ALUNO")
//                        .requestMatchers("/pagamentos/**").hasAuthority("ROLE_ALUNO")
//
//                        // 4. PERSONAL: Acesso exclusivo às suas rotas
//                        .requestMatchers("/api/personal/**").hasAuthority("ROLE_PERSONAL")
//
//                        // Qualquer outra coisa exige estar autenticado
//                        .anyRequest().authenticated()
//                )
//                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
//                .build();
//    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize

                                .requestMatchers("/ws/**").permitAll()
                                .requestMatchers("/chat").permitAll()
                                .requestMatchers("/api/chat/**").authenticated()

                                .requestMatchers("/css/**", "/js/**", "/favicon.ico", "/", "/login", "/usuarios/novo", "/auth/login").permitAll()


                                .requestMatchers("/admin/dashboard", "/dashboard-aluno", "/dashboard-personal", "/meus-treinos", "/gerenciar-treinos").permitAll()


//                        .requestMatchers("/usuarios/**").hasAuthority("ROLE_ADMIN")
                                .requestMatchers("/usuarios/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_PERSONAL")
                                .requestMatchers("/api/aluno/**").hasAuthority("ROLE_ALUNO")
                                .requestMatchers("/api/personal/**").hasAuthority("ROLE_PERSONAL")
                                .requestMatchers("/api/conexoes/**").authenticated()

                                .anyRequest().authenticated()
                )
                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}