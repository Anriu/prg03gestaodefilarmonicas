package br.com.ifba;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifica se o contexto Spring sobe sem erros (beans, repositórios e mapeamentos JPA).
 *
 * @author anriu
 */
@SpringBootTest
class DemoApplicationTests {

    /** Passa se a aplicação inicializar; qualquer erro de configuração faz o teste falhar. */
    @Test
    void contextLoads() {
    }
}
