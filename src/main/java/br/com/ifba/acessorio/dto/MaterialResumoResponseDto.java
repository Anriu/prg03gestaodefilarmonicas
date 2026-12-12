package br.com.ifba.acessorio.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Visão resumida de um material, usada dentro da resposta da entrega.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MaterialResumoResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Tipo do material. */
    @JsonProperty(value = "tipo")
    private String tipo;

    /** Marca. */
    @JsonProperty(value = "marca")
    private String marca;

    /** Modelo. */
    @JsonProperty(value = "modelo")
    private String modelo;
}
