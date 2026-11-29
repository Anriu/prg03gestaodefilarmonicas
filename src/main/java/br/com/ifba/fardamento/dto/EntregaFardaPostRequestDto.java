package br.com.ifba.fardamento.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para registrar uma entrega de farda (POST).
 * Músico e peças chegam apenas pelos IDs e são resolvidos no Service.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EntregaFardaPostRequestDto {

    /** ID do músico que recebeu as peças. */
    @JsonProperty(value = "musicoId")
    private Long musicoId;

    /** Data da entrega (AAAA-MM-DD). Se não informada, usa a data de hoje. */
    @JsonProperty(value = "dataEntrega")
    private LocalDate dataEntrega;

    /** Data prevista para devolução (AAAA-MM-DD). */
    @JsonProperty(value = "dataDevolucaoPrevista")
    private LocalDate dataDevolucaoPrevista;

    /** IDs das peças entregues. */
    @JsonProperty(value = "pecaIds")
    private List<Long> pecaIds;
}
