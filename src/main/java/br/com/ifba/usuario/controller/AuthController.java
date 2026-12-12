package br.com.ifba.usuario.controller;

import br.com.ifba.usuario.dto.CadastroPostRequestDto;
import br.com.ifba.usuario.dto.EsqueciSenhaPostRequestDto;
import br.com.ifba.usuario.dto.LoginPostRequestDto;
import br.com.ifba.usuario.dto.RedefinirSenhaPostRequestDto;
import br.com.ifba.usuario.dto.TokenGetResponseDto;
import br.com.ifba.usuario.service.PedidoCadastroIService;
import br.com.ifba.usuario.service.UsuarioIService;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller do login, do pedido de cadastro e da recuperação de senha. São as rotas que não exigem token.
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/auth")
@RequiredArgsConstructor
public class AuthController {

    /** Regras de negócio de usuário e login. */
    private final UsuarioIService usuarioService;
    /** Regras dos pedidos de cadastro feitos pelo site. */
    private final PedidoCadastroIService pedidoCadastroService;

    /**
     * Faz login e devolve o token JWT.
     * Rota: POST http://localhost:8080/auth/login
     * @param loginPostRequestDto login (e-mail) e senha.
     * @return o {@link TokenGetResponseDto} com status 200 (OK), ou 401 se o login ou a senha estiverem errados.
     */
    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TokenGetResponseDto> login(@Valid @RequestBody LoginPostRequestDto loginPostRequestDto) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(usuarioService.login(loginPostRequestDto));
    }

    /**
     * Pede o link de recuperação de senha por e-mail.
     * Rota: POST http://localhost:8080/auth/esqueciasenha
     * A resposta é sempre a mesma, exista ou não a conta.
     * @param dados e-mail da conta.
     * @return mensagem com status 200 (OK).
     */
    @PostMapping(path = "/esqueciasenha", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, String>> esqueciSenha(@Valid @RequestBody EsqueciSenhaPostRequestDto dados) {
        usuarioService.solicitarRecuperacao(dados.getLogin());
        return ResponseEntity.status(HttpStatus.OK)
                .body(Map.of("message", "Se o e-mail estiver cadastrado, enviamos um link para criar uma senha nova."));
    }

    /**
     * Cria a senha nova com o código recebido por e-mail.
     * Rota: POST http://localhost:8080/auth/redefinirsenha
     * @param dados código e nova senha.
     * @return mensagem com status 200 (OK), ou 400 se o código for inválido ou estiver vencido.
     */
    @PostMapping(path = "/redefinirsenha", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, String>> redefinirSenha(@Valid @RequestBody RedefinirSenhaPostRequestDto dados) {
        usuarioService.redefinirSenha(dados.getToken(), dados.getNovaSenha());
        return ResponseEntity.status(HttpStatus.OK)
                .body(Map.of("message", "Senha alterada. Entre com a senha nova."));
    }

    /**
     * A pessoa pede uma conta pelo site. A conta só funciona depois que o admin ou o maestro aprovar.
     * Rota: POST http://localhost:8080/auth/cadastro
     * @param dados nome, e-mail e senha.
     * @return mensagem com status 201 (Created), ou 400 se o e-mail já tiver conta ou pedido.
     */
    @PostMapping(path = "/cadastro", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, String>> cadastro(@Valid @RequestBody CadastroPostRequestDto dados) {
        pedidoCadastroService.solicitar(dados.getNome(), dados.getLogin(), dados.getSenha());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Pedido enviado. Você poderá entrar assim que a coordenação aprovar."));
    }
}
