package br.com.ifba.material.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Visão resumida de uma partitura, usada dentro de outras respostas (parte instrumental, apresentação).
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PartituraResumoResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Nome (título) da obra. */
    @JsonProperty(value = "nome")
    private String nome;

    /** Compositor. */
    @JsonProperty(value = "compositor")
    private String compositor;
}
