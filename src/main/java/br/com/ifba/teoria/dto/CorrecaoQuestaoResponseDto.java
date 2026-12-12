package br.com.ifba.teoria.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Correção de uma questão, mostrada depois que o aluno responde.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CorrecaoQuestaoResponseDto {

    /** ID da questão. */
    @JsonProperty(value = "questaoId")
    private Long questaoId;

    /** Pergunta. */
    @JsonProperty(value = "enunciado")
    private String enunciado;

    /** Alternativa escolhida (nulo se em branco). */
    @JsonProperty(value = "respostaDada")
    private Integer respostaDada;

    /** Alternativa certa. */
    @JsonProperty(value = "respostaCorreta")
    private Integer respostaCorreta;

    /** Se acertou. */
    @JsonProperty(value = "acertou")
    private Boolean acertou;

    /** Explicação. */
    @JsonProperty(value = "explicacao")
    private String explicacao;
}
