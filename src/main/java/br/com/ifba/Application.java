package br.com.ifba;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal: inicializa o contexto Spring Boot.
 *
 * <p>As telas Swing foram removidas; a aplicação agora sobe apenas as
 * camadas de Controller, Service e Repository.</p>
 *
 * @author anriu
 */
@Slf4j
@SpringBootApplication
public class Application {

    /**
     * Ponto de entrada: sobe o servidor e todos os beans do Spring.
     *
     * @param args argumentos de linha de comando (não usados).
     */
    public static void main(String[] args) {

        log.info("Inicializando sistema Spring Boot");

        SpringApplication.run(Application.class, args);

        log.info("Contexto Spring inicializado com sucesso");
    }
}
