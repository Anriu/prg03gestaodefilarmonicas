package br.com.ifba.material.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
    @NotBlank(message = "O modelo da estante é obrigatório.")
    @Size(max = 255, message = "O modelo deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "modelo")
    private String modelo;

    /** Observações livres. */
    @Size(max = 255, message = "As observações devem ter no máximo 255 caracteres.")
    @JsonProperty(value = "observacoes")
    private String observacoes;
}
