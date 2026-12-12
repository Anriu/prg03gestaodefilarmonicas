package br.com.ifba.teoria.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Progresso do aluno em uma lição: quantas vezes respondeu e a melhor nota.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProgressoLicaoResponseDto {

    /** Lição (resumo). */
    @JsonProperty(value = "licao")
    private LicaoResumoResponseDto licao;

    /** Quantas vezes respondeu (0 se ainda não fez). */
    @JsonProperty(value = "tentativas")
    private Integer tentativas;

    /** Melhor nota (nulo se ainda não fez). */
    @JsonProperty(value = "melhorNota")
    private Double melhorNota;

    /** Quando respondeu pela última vez. */
    @JsonProperty(value = "ultimaTentativa")
    private LocalDateTime ultimaTentativa;
}
