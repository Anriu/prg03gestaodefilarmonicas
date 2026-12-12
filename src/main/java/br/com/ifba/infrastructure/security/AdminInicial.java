package br.com.ifba.infrastructure.security;

import br.com.ifba.usuario.service.UsuarioIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Cria o primeiro administrador ao subir a aplicação, se ainda não existir nenhum.
 * Sem ele, ninguém conseguiria entrar para cadastrar os outros usuários.
 *
 * <p>Login e senha vêm de {@code app.admin.login} e {@code app.admin.senha}.
 * Troque a senha depois do primeiro acesso (rota {@code /minhaconta/senha}).</p>
 *
 * @author anriu
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInicial implements CommandLineRunner {

    /** Regras de negócio de usuário. */
    private final UsuarioIService usuarioService;

    /** E-mail do administrador inicial. */
    @Value("${app.admin.login}")
    private String login;

    /** Senha do administrador inicial. */
    @Value("${app.admin.senha}")
    private String senha;

    /**
     * Executa ao subir a aplicação.
     *
     * @param args argumentos de linha de comando (não usados).
     */
    @Override
    public void run(String... args) {
        if (usuarioService.criarAdminInicial(login, senha)) {
            log.info("Administrador inicial criado: {}", login);
        }
    }
}
