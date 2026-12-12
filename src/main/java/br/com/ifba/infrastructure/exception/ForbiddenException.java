package br.com.ifba.infrastructure.exception;

import java.io.Serial;

/**
 * Usuário autenticado sem permissão para a ação. Retorna HTTP 403 (Forbidden).
 * (ex.: músico tentando abrir a parte de outro naipe)
 *
 * @author anriu
 */
public class ForbiddenException extends RuntimeException {

    /** Versão da classe para serialização. */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * @param message mensagem de erro exibida a quem chamou a API.
     */
    public ForbiddenException(final String message) {
        super(message);
    }
}
