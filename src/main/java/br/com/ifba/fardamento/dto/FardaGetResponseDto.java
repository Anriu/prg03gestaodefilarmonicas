package br.com.ifba.fardamento.dto;

import br.com.ifba.fardamento.entity.TipoFarda;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma farda.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FardaGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Nome do conjunto. */
    @JsonProperty(value = "nome")
    private String nome;

    /** Modelo (MASCULINA ou FEMININA). */
    @JsonProperty(value = "tipoFarda")
    private TipoFarda tipoFarda;

    /** Peças que compõem a farda. */
    @JsonProperty(value = "pecas")
    private List<PecaFardamentoGetResponseDto> pecas;
}
