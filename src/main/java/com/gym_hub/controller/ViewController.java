package com.gym_hub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/home")
    public String home() {
        return "home";
    }

    @GetMapping("/usuarios/novo")
    public String telaCadastro() {
        return "cadastro-aluno";
    }

    // ADICIONE ESTA LINHA AQUI:
    @GetMapping("/dashboard-aluno")
    public String dashboardAluno() {
        return "dashboard-aluno"; // Deve ser o nome exato do arquivo .html
    }

    @GetMapping("/dashboard-personal")
    public String dashboardPersonal() {
        return "dashboard-personal";
    }

    @GetMapping("/") // A raiz do site agora é a Home bonitona
    public String index() {
        return "index";
    }

    @GetMapping("/admin/dashboard") // O que era /home vira isso
    public String dashboardAdmin() {
        return "dashboard-admin";
    }

    @GetMapping("/meus-treinos")
    public String meusTreinos() {
        return "meus-treinos"; // Nome do arquivo .html criado acima
    }

    @GetMapping("/gerenciar-treinos")
    public String gerenciarTreinos() {
        return "gerenciar-treinos";
    }

    @GetMapping("/chat")
    public String chat() {
        return "chat";
    }
}