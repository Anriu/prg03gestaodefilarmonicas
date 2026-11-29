package br.com.ifba.fardamento.dto;

import br.com.ifba.fardamento.entity.StatusFarda;
import br.com.ifba.fardamento.entity.TipoPecaFardamento;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma peça de fardamento.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PecaFardamentoGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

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
