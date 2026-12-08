package br.com.ifba.infrastructure.exception;

import java.io.Serial;

/**
 * Exceção para violações de regras de negócio
 * (ex.: excluir um instrumento em uso). Retorna HTTP 400 (Bad Request).
 *
 * @author anriu
 */
public class BusinessException extends RuntimeException {

    /** Versão da classe para serialização. */
    @Serial
    private static final long serialVersionUID = 1L;

    /** Cria a exceção sem mensagem. */
    public BusinessException() {
        super();
    }

    /**
     * @param message mensagem de erro exibida a quem chamou a API.
     */
    public BusinessException(final String message) {
        super(message);
    }

    /**
     * @param cause causa original.
     */
    public BusinessException(final Throwable cause) {
        super(cause);
    }

    /**
     * @param message mensagem de erro exibida a quem chamou a API.
     * @param cause   causa original.
     */
    public BusinessException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
