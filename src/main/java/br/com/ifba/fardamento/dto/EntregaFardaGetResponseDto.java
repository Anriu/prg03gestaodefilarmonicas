package br.com.ifba.fardamento.dto;

import br.com.ifba.pessoa.dto.PessoaResumoResponseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma entrega de farda.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EntregaFardaGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Músico que recebeu as peças (resumo). */
    @JsonProperty(value = "musico")
    private PessoaResumoResponseDto musico;

    /** Data da entrega (AAAA-MM-DD). Se não informada, usa a data de hoje. */
    @JsonProperty(value = "dataEntrega")
    private LocalDate dataEntrega;

    /** Data prevista para devolução (AAAA-MM-DD). */
    @JsonProperty(value = "dataDevolucaoPrevista")
    private LocalDate dataDevolucaoPrevista;

    /** Peças entregues. */
    @JsonProperty(value = "pecasEntregues")
    private List<PecaFardamentoGetResponseDto> pecasEntregues;
}
