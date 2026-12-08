package br.com.ifba.infrastructure.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * Corpo JSON padronizado devolvido em todos os erros da API.
 *
 * @author anriu
 */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    /** Momento em que o erro ocorreu. */
    @JsonProperty("timestamp")
    private final LocalDateTime timestamp = LocalDateTime.now();

    /** Código HTTP (ex.: 400, 404). */
    @JsonProperty("status")
    private final int status;

    /** Mensagem legível do erro. */
    @JsonProperty("message")
    private final String message;

    /** Erros de validação no formato "campo: mensagem" (só aparece quando há campos inválidos). */
    @JsonProperty("errors")
    private List<String> errors;

    /** Stack trace, enviado apenas se {@code server.error.include-exception=true}. */
    @JsonProperty("stackTrace")
    private String stackTrace;

    /**
     * @param status  código HTTP do erro.
     * @param message mensagem exibida a quem chamou a API.
     */
    public ErrorResponse(final int status, final String message) {
        this.status = status;
        this.message = message;
    }
}
