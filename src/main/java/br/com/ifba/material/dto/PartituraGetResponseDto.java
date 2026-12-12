package br.com.ifba.material.dto;

import br.com.ifba.material.entity.TipoMusica;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma partitura, com as partes instrumentais resumidas.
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

    /** Compositor (autor) da obra. */
    @JsonProperty(value = "compositor")
    private String compositor;

    /** Arranjador. */
    @JsonProperty(value = "arranjador")
    private String arranjador;

    /** Ano de publicação. */
    @JsonProperty(value = "anoPublicacao")
    private Integer anoPublicacao;

    /** Estilo. */
    @JsonProperty(value = "estilo")
    private String estilo;

    /** Formato da obra. */
    @JsonProperty(value = "tipo")
    private TipoMusica tipo;

    /** Nome do arquivo PDF da grade; {@code null} se ainda não foi enviada. */
    @JsonProperty(value = "gradeMaestro")
    private String gradeMaestro;

    /** Partes instrumentais da obra. */
    @JsonProperty(value = "partes")
    private List<ParteInstrumentalResumoResponseDto> partes;
}
