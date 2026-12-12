package br.com.ifba.acessorio.dto;

import br.com.ifba.pessoa.dto.PessoaResumoResponseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma entrega de material.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EntregaMaterialGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Músico que recebeu (resumo). */
    @JsonProperty(value = "musico")
    private PessoaResumoResponseDto musico;

    /** Material entregue (resumo). */
    @JsonProperty(value = "material")
    private MaterialResumoResponseDto material;

    /** Quantidade entregue. */
    @JsonProperty(value = "quantidade")
    private Integer quantidade;

    /** Data da entrega. */
    @JsonProperty(value = "dataEntrega")
    private LocalDate dataEntrega;
}
