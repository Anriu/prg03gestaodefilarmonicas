package br.com.ifba.acessorio.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para registrar a entrega de um material a um músico (POST).
 * A quantidade entregue é descontada do estoque do material.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EntregaMaterialPostRequestDto {

    /** ID do músico que recebe o material. */
    @NotNull(message = "O músico (musicoId) é obrigatório.")
    @JsonProperty(value = "musicoId")
    private Long musicoId;

    /** ID do material entregue. */
    @NotNull(message = "O material (materialId) é obrigatório.")
    @JsonProperty(value = "materialId")
    private Long materialId;

    /** Quantidade entregue. */
    @NotNull(message = "A quantidade é obrigatória.")
    @Positive(message = "A quantidade deve ser maior que zero.")
    @JsonProperty(value = "quantidade")
    private Integer quantidade;

    /** Data da entrega (AAAA-MM-DD). Se não informada, usa a data de hoje. */
    @PastOrPresent(message = "A data de entrega não pode estar no futuro.")
    @JsonProperty(value = "dataEntrega")
    private LocalDate dataEntrega;
}
