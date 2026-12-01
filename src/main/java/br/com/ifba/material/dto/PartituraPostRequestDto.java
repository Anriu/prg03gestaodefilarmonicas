package br.com.ifba.material.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
    @NotBlank(message = "O nome da partitura é obrigatório.")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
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
