package br.com.ifba.infrastructure.email;

import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Envia e-mails pela API HTTP do Brevo (plano gratuito), usando o {@link WebClient}.
 * Usamos HTTP em vez de SMTP porque servidores gratuitos costumam bloquear as portas de SMTP.
 *
 * <p>Configuração (variáveis de ambiente, nunca no código): {@code BREVO_API_KEY} e
 * {@code EMAIL_REMETENTE} (e-mail verificado no Brevo).</p>
 *
 * @author anriu
 */
@Slf4j
@Service
public class EmailService implements EmailIService {

    /** Cliente HTTP já apontado para a API do Brevo. */
    private final WebClient brevo;
    /** Chave da API do Brevo; vazia quando o envio não está configurado. */
    private final String chave;
    /** E-mail do remetente, verificado no Brevo. */
    private final String remetente;

    /**
     * @param chave chave da API do Brevo ({@code app.email.brevo-chave}).
     * @param remetente e-mail do remetente ({@code app.email.remetente}).
     */
    public EmailService(@Value("${app.email.brevo-chave}") String chave,
                        @Value("${app.email.remetente}") String remetente) {
        this.chave = chave;
        this.remetente = remetente;
        this.brevo = WebClient.builder().baseUrl("https://api.brevo.com/v3").build();
    }

    /** Monta o pedido para o Brevo e envia sem bloquear; falhas vão só para o log. */
    @Override
    public void enviar(String para, String assunto, String texto) {
        if (chave == null || chave.isBlank() || remetente == null || remetente.isBlank()) {
            log.warn("Envio de e-mail não configurado (BREVO_API_KEY e EMAIL_REMETENTE). E-mail para {} não enviado.", para);
            return;
        }
        Map<String, Object> corpo = Map.of(
                "sender", Map.of("name", "Filarmônica 25 de Fevereiro", "email", remetente),
                "to", List.of(Map.of("email", para)),
                "subject", assunto,
                "textContent", texto);
        brevo.post()
                .uri("/smtp/email")
                .header("api-key", chave)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(corpo)
                .retrieve()
                .toBodilessEntity()
                .subscribe(
                        resposta -> log.info("E-mail enviado para {}", para),
                        erro -> log.error("Falha ao enviar e-mail para {}: {}", para, erro.getMessage()));
    }
}
