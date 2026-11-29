package br.com.ifba.fardamento.dto;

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
    @JsonProperty(value = "tipoPeca")
    private TipoPecaFardamento tipoPeca;

    /** Tamanho (ex.: P, M, 42). */
    @JsonProperty(value = "tamanho")
    private String tamanho;

    /** Quantidade em estoque. */
    @JsonProperty(value = "quantidadeEstoque")
    private Integer quantidadeEstoque;

    /** Situação (ex.: DISPONIVEL). */
    @JsonProperty(value = "statusFarda")
    private StatusFarda statusFarda;

    /** Observações livres. */
    @JsonProperty(value = "observacoes")
    private String observacoes;
}
