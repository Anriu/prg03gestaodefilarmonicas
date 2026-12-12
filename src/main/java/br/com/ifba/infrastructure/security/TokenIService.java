package br.com.ifba.infrastructure.security;

import br.com.ifba.usuario.entity.Usuario;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Contrato para gerar os tokens JWT entregues no login.
 *
 * @author anriu
 */
public interface TokenIService {

    /** Emissor gravado em todo token ({@code iss}) e conferido na validação. */
    String EMISSOR = "gestao-filarmonicas";

    /**
     * Gera um token assinado para o usuário. O token leva o login (subject),
     * o perfil, o ID do usuário e a versão dos tokens dele, e expira depois de
     * {@code jwt.expiracao-horas}.
     *
     * @param usuario usuário que fez login.
     * @return o token gerado, com o valor e a data de expiração.
     */
    Jwt gerarToken(Usuario usuario);
}
