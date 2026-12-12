package br.com.ifba.teoria.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Resultado de um exercício respondido: nota e correção de cada questão.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultadoExercicioResponseDto {

    /** ID da lição. */
    @JsonProperty(value = "licaoId")
    private Long licaoId;

    /** Quantas acertou. */
    @JsonProperty(value = "acertos")
    private Integer acertos;

    /** Quantas questões havia. */
    @JsonProperty(value = "totalQuestoes")
    private Integer totalQuestoes;

    /** Nota de 0 a 10. */
    @JsonProperty(value = "nota")
    private Double nota;

    /** Correção de cada questão. */
    @JsonProperty(value = "correcao")
    private List<CorrecaoQuestaoResponseDto> correcao;
}
