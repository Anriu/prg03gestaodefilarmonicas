package br.com.ifba.teoria.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma questão para a equipe, com gabarito e explicação.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestaoGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Lição (resumo). */
    @JsonProperty(value = "licao")
    private LicaoResumoResponseDto licao;

    /** Posição no exercício. */
    @JsonProperty(value = "ordem")
    private Integer ordem;

    /** Pergunta. */
    @JsonProperty(value = "enunciado")
    private String enunciado;

    /** Alternativas. */
    @JsonProperty(value = "alternativas")
    private List<String> alternativas;

    /** Posição da alternativa certa (começa em 0). */
    @JsonProperty(value = "respostaCorreta")
    private Integer respostaCorreta;

    /** Explicação. */
    @JsonProperty(value = "explicacao")
    private String explicacao;
}
