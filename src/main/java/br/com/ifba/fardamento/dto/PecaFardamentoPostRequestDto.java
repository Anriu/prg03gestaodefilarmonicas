package br.com.ifba.fardamento.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import br.com.ifba.fardamento.entity.StatusFarda;
import br.com.ifba.fardamento.entity.TipoPecaFardamento;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar uma peça de fardamento (POST).
 * Não recebe o {@code id}, que é gerado pelo banco.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PecaFardamentoPostRequestDto {

    /** Tipo da peça (ex.: BLUSA, CALCA). */
    @NotNull(message = "O tipo da peça é obrigatório.")
    @JsonProperty(value = "tipoPeca")
    private TipoPecaFardamento tipoPeca;

    /** Tamanho (ex.: P, M, 42). */
    @NotBlank(message = "O tamanho é obrigatório.")
    @Size(max = 20, message = "O tamanho deve ter no máximo 20 caracteres.")
    @JsonProperty(value = "tamanho")
    private String tamanho;

    /** Quantidade em estoque. */
    @PositiveOrZero(message = "A quantidade em estoque não pode ser negativa.")
    @JsonProperty(value = "quantidadeEstoque")
    private Integer quantidadeEstoque;

    /** Situação (ex.: DISPONIVEL). */
    @JsonProperty(value = "statusFarda")
    private StatusFarda statusFarda;

    /** Observações livres. */
    @Size(max = 255, message = "As observações devem ter no máximo 255 caracteres.")
    @JsonProperty(value = "observacoes")
    private String observacoes;
}
