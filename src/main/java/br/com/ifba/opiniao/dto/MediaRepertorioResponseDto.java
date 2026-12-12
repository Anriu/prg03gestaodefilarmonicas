package br.com.ifba.opiniao.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Média das avaliações de uma música do repertório. Montado direto pela consulta do repository.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MediaRepertorioResponseDto {

    /** ID da partitura. */
    @JsonProperty(value = "partituraId")
    private Long partituraId;

    /** Nome da música. */
    @JsonProperty(value = "nome")
    private String nome;

    /** Média das notas (1 a 5). */
    @JsonProperty(value = "media")
    private Double media;

    /** Quantas avaliações a música recebeu. */
    @JsonProperty(value = "quantidade")
    private Long quantidade;
}
