package com.yama.finplus.infra.email;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;


@Service
@ConditionalOnProperty(name = "app.email.provedor", havingValue = "brevo")
public class BrevoEmailService implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(BrevoEmailService.class.getName());
    private static final String URL = "https://api.brevo.com/v3/smtp/email";

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper mapper = new ObjectMapper();

    private final String apiKey;
    private final String remetenteEmail;
    private final String remetenteNome;
    public BrevoEmailService(@Value("${brevo.api-key}") String apiKey,
                             @Value("${brevo.remetente.email}") String remetenteEmail,
                             @Value("${brevo.remetente.nome}") String remetenteNome) {
        this.apiKey = apiKey;
        this.remetenteEmail = remetenteEmail;
        this.remetenteNome = remetenteNome;
    }


    public void enviarRedefinicao(String destino, String link){
        try {
            String html = "<p>Você pediu para redefinir sua senha no FinPlus.</p>"
                    + "<p><a href=\"" + link + "\">Criar nova senha</a></p>"
                    + "<p>O link vale por 30 minutos. Se não foi você, ignore este e-mail.</p>";
            ;
            // o ObjectMapper monta o JSON e cuida de aspas e acentos
            Map<String, Object> corpo = Map.of(
                    "sender", Map.of("name", remetenteNome, "email", remetenteEmail),
                    "to", List.of(Map.of("email", destino)),
                    "subject", "FinPlus: redefinição de senha",
                    "htmlContent", html);

            var requisicao = HttpRequest.newBuilder(URI.create(URL))
                    .timeout(Duration.ofSeconds(15))
                    .header("api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .header("accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(corpo)))
                    .build();

            var resposta = http.send(requisicao, HttpResponse.BodyHandlers.ofString());
            if (resposta.statusCode() >= 300) {
                log.error("Brevo recusou o envio ({}): {}", resposta.statusCode(), resposta.body());
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Envio de e-mail interrompido...", e);

        } catch (Exception e) {
            log.error("Falha ao enviar o email..", e);
        }

    }



}
