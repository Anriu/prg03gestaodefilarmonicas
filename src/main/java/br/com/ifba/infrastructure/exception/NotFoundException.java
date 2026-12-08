package br.com.ifba.infrastructure.exception;

import java.io.Serial;

/**
 * Exceção para recursos que não existem no banco (ex.: ID inexistente).
 * Retorna HTTP 404 (Not Found).
 *
 * @author anriu
 */
public class NotFoundException extends RuntimeException {

    /** Versão da classe para serialização. */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * @param message mensagem de erro exibida a quem chamou a API.
     */
    public NotFoundException(final String message) {
        super(message);
    }
}
