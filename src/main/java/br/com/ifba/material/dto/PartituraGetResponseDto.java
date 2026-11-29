package br.com.ifba.material.dto;

import br.com.ifba.instrumento.dto.InstrumentoResumoResponseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma partitura.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PartituraGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Nome (título) da obra. */
    @JsonProperty(value = "nome")
    private String nome;

    /** Arranjador. */
    @JsonProperty(value = "arranjador")
    private String arranjador;

    /** Compositor. */
    @JsonProperty(value = "compositor")
    private String compositor;

    /** Estilo (ex.: Dobrado, Marcha, Frevo). */
    @JsonProperty(value = "estilo")
    private String estilo;

    /** Tipo musical. */
    @JsonProperty(value = "tipoMusical")
    private String tipoMusical;

    /** Instrumentos contemplados (resumo). */
    @JsonProperty(value = "instrumentos")
    private List<InstrumentoResumoResponseDto> instrumentos;
}
