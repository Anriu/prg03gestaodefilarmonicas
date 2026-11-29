package br.com.ifba.material.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar uma partitura (POST).
 * Os instrumentos chegam apenas pelos IDs e são resolvidos no Service.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PartituraPostRequestDto {

    /** Nome (título) da obra. */
    @JsonProperty(value = "nome")
    private String nome;

    /** Arranjador. */
    @JsonProperty(value = "arranjador")
    private String arranjador;

    /** Compositor. */
    @JsonProperty(value = "compositor")
    private String compositor;

    /** Estilo (ex.: Dobrado, Marcha, Frevo). */
    @JsonProperty(value = "estilo")
    private String estilo;

    /** Tipo musical. */
    @JsonProperty(value = "tipoMusical")
    private String tipoMusical;

    /** IDs dos instrumentos contemplados pela partitura. */
    @JsonProperty(value = "instrumentoIds")
    private List<Long> instrumentoIds;
}
