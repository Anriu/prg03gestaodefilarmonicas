package br.com.ifba.material.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar uma estante (POST).
 * Não recebe o {@code id}, que é gerado pelo banco.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EstantePostRequestDto {

    /** Modelo da estante. */
    @JsonProperty(value = "modelo")
    private String modelo;

    /** Observações livres. */
    @JsonProperty(value = "observacoes")
    private String observacoes;
}
