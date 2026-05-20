package com.gym_hub.service;

import com.gym_hub.model.LogTreino;
import com.gym_hub.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class OpenAiService {

    @Value("${openai.api.key}")
    private String apiKey;

    private final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";

    public String gerarDicaPersonalizada(Usuario aluno, List<LogTreino> historico) {
        if (historico.isEmpty()) {
            return "🤖 IA: Ainda não encontrei registros de treinos concluídos. Marque seu primeiro treino no botão 'Marcar Concluído' para eu começar a te analisar!";
        }

        RestTemplate restTemplate = new RestTemplate();

        // 1. Criar o Prompt (Instrução para a IA)
        StringBuilder prompt = new StringBuilder();
        prompt.append("Você é um Personal Trainer de elite. Analise os dados de ").append(aluno.getNome())
                .append(". Peso: ").append(aluno.getPeso()).append("kg, Altura: ").append(aluno.getAltura()).append("m. ")
                .append("Condições de saúde: ").append(aluno.getCondicoesSaude()).append(".\n")
                .append("Histórico dos últimos treinos:\n");

        for (LogTreino log : historico) {
            prompt.append("- Data: ").append(log.getData())
                    .append(", Treino: ").append(log.getTreino().getNome())
                    .append(", Carga: ").append(log.getPesoUtilizado()).append("kg")
                    .append(", Repetições: ").append(log.getRepeticoesFeitas()).append("\n");
        }

        prompt.append("\nCom base nisso, dê uma dica técnica bem curta (máximo 3 frases) e motivadora sobre progressão de carga ou ajuste de postura.");

        // 2. Montar o Corpo da Requisição para a OpenAI
        Map<String, Object> body = new HashMap<>();
        body.put("model", "gpt-3.5-turbo");
        body.put("messages", List.of(
                Map.of("role", "system", "content", "Você é um assistente de academia focado em performance."),
                Map.of("role", "user", "content", prompt.toString())
        ));
        body.put("max_tokens", 150);

        // 3. Configurar Headers (Autenticação)
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(OPENAI_URL, entity, Map.class);

            // Extrair a resposta da estrutura complexa do JSON da OpenAI
            List choices = (List) response.getBody().get("choices");
            Map firstChoice = (Map) choices.get(0);
            Map message = (Map) firstChoice.get("message");

            return "🤖 IA: " + message.get("content").toString();

        } catch (Exception e) {
            System.err.println("Erro ao chamar OpenAI: " + e.getMessage());
            return "🤖 IA: Opa, tive um probleminha para analisar seus dados agora. Mas não pare! Continue focado no próximo treino.";
        }
    }

    public String responderChatLivre(String pergunta) {
        RestTemplate restTemplate = new RestTemplate();
        Map<String, Object> body = new HashMap<>();
        body.put("model", "gpt-3.5-turbo");
        body.put("messages", List.of(
                Map.of("role", "system", "content", "Você é um personal trainer virtual e nutricionista de uma academia. Responda de forma direta, motivadora e curta em no máximo 3 parágrafos."),
                Map.of("role", "user", "content", pergunta)
        ));
        body.put("max_tokens", 300);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(OPENAI_URL, entity, Map.class);
            List choices = (List) response.getBody().get("choices");
            Map firstChoice = (Map) choices.get(0);
            Map message = (Map) firstChoice.get("message");
            return message.get("content").toString();
        } catch (Exception e) {
            return "Desculpe, estou concentrado levantando peso agora! Tente de novo em alguns instantes.";
        }
    }

}