package br.com.ifba.infrastructure.exception;

import java.io.Serial;

/**
 * Usuário não autenticado ou login inválido. Retorna HTTP 401 (Unauthorized).
 * (ex.: login ou senha errados)
 *
 * @author anriu
 */
public class UnauthorizedException extends RuntimeException {

    /** Versão da classe para serialização. */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * @param message mensagem de erro exibida a quem chamou a API.
     */
    public UnauthorizedException(final String message) {
        super(message);
    }
}
