package br.com.ifba.client;

import br.com.ifba.material.dto.EstantePostRequestDto;
import br.com.ifba.usuario.dto.LoginPostRequestDto;
import br.com.ifba.usuario.dto.TokenGetResponseDto;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Cliente da nossa própria API, feito com o {@link WebClient} (cliente HTTP reativo do Spring).
 *
 * <p>Para testar: suba a aplicação ({@code Application}) e depois execute o {@code main}
 * desta classe. As respostas aparecem no log.</p>
 *
 * @author anriu
 */
@Log4j2
public class SpringClient {

    /**
     * Faz login, depois um GET em {@code /findall} e um POST em {@code /save} na API de
     * estantes, e mostra as respostas no log. A aplicação precisa estar rodando.
     *
     * @param args argumentos de linha de comando (não usados).
     */
    public static void main(String[] args) {
        // A API exige login: primeiro pedimos o token com o administrador inicial.
        // A senha não fica no código (repositório público): vem do APP_ADMIN_SENHA do arquivo .env.
        WebClient auth = WebClient.builder()
                .baseUrl("http://localhost:8080/auth/")
                .defaultHeader(HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON_VALUE)
                .build();

        TokenGetResponseDto token = auth.post()
                .uri("/login")
                .body(Mono.just(new LoginPostRequestDto("admin@f25.com", senhaDoAdmin())), LoginPostRequestDto.class)
                .retrieve()
                .bodyToMono(TokenGetResponseDto.class)
                .block();

        // Builder: monta o WebClient passo a passo, com a URL base da API e o token em todas as requisições.
        WebClient webClient = WebClient.builder()
                .baseUrl("http://localhost:8080/estantes/")
                .defaultHeader(HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token.getToken())
                .build();

        // Requisição síncrona GET: lista as estantes (primeira página).
        String response = webClient.get()
                .uri("/findall")
                .retrieve()
                .bodyToMono(String.class)
                .block(); // Bloqueia até receber a resposta

        log.info(response);

        // Requisição POST: cadastra uma estante nova.
        EstantePostRequestDto estantePostRequestDto = new EstantePostRequestDto();
        estantePostRequestDto.setModelo("Estante dobrável");
        estantePostRequestDto.setObservacoes("Cadastrada pelo SpringClient");

        response = webClient.post()
                .uri("/save")
                .body(Mono.just(estantePostRequestDto), EstantePostRequestDto.class)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        log.info(response);
    }

    /**
     * Lê a senha do administrador da variável de ambiente {@code APP_ADMIN_SENHA} ou, se ela não
     * existir, do arquivo {@code .env} na raiz do projeto (o mesmo que o Spring lê).
     *
     * @return a senha do administrador inicial.
     */
    private static String senhaDoAdmin() {
        String senha = System.getenv("APP_ADMIN_SENHA");
        if (senha != null && !senha.isBlank()) {
            return senha;
        }
        java.util.Properties env = new java.util.Properties();
        try (var leitor = java.nio.file.Files.newBufferedReader(java.nio.file.Path.of(".env"))) {
            env.load(leitor);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Defina APP_ADMIN_SENHA no arquivo .env (veja .env.example).", e);
        }
        return env.getProperty("APP_ADMIN_SENHA");
    }
}
