package br.com.ifba.pessoa.config;

import br.com.ifba.pessoa.service.PessoaIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Ao subir a aplicação, gera matrícula para as pessoas cadastradas antes da
 * matrícula automática existir. Quem já tem matrícula não é alterado.
 *
 * @author anriu
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MatriculasIniciais implements CommandLineRunner {

    /** Regras de negócio de pessoa. */
    private final PessoaIService pessoaService;

    /**
     * Executa ao subir a aplicação.
     *
     * @param args argumentos de linha de comando (não usados).
     */
    @Override
    public void run(String... args) {
        int geradas = pessoaService.gerarMatriculasFaltantes();
        if (geradas > 0) {
            log.info("Matrículas geradas para {} pessoa(s) sem matrícula.", geradas);
        }
    }
}
