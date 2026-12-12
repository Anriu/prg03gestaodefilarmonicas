package br.com.ifba.material.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma parte instrumental.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParteInstrumentalGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Partitura a que a parte pertence (resumo). */
    @JsonProperty(value = "partitura")
    private PartituraResumoResponseDto partitura;

    /** Voz da parte. */
    @JsonProperty(value = "voz")
    private String voz;

    /** Naipe que recebe a parte. */
    @JsonProperty(value = "naipe")
    private String naipe;

    /** Nome do arquivo PDF; {@code null} se ainda não foi enviado. */
    @JsonProperty(value = "arquivo")
    private String arquivo;

    /** Página inicial dentro do PDF. */
    @JsonProperty(value = "paginaInicial")
    private Integer paginaInicial;

    /** Página final dentro do PDF. */
    @JsonProperty(value = "paginaFinal")
    private Integer paginaFinal;

    /** Se os alunos podem abrir esta parte para estudar. */
    @JsonProperty(value = "liberadaParaAlunos")
    private Boolean liberadaParaAlunos;
}
