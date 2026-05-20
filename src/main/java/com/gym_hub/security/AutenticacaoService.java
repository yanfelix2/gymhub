package com.gym_hub.security;

import com.gym_hub.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AutenticacaoService implements UserDetailsService {

    private final UsuarioRepository repository;

    public AutenticacaoService(UsuarioRepository repository) {
        this.repository = repository;
    }

//    @Override
//    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        // O Spring Security chama esse método automaticamente no momento do login
//        // para procurar o e-mail que o usuário digitou no banco.
//        var usuario = repository.findByEmail(username);
//
//        if (usuario == null) {
//            throw new UsernameNotFoundException("Usuário não encontrado");
//        }
//
//        return usuario;
//    }
@Override
public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    // Usamos o orElseThrow: ele tenta pegar o usuário da caixa (Optional).
    // Se estiver vazio, ele já lança a exceção que você queria.
    return repository.findByEmail(username)
            .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
}
}