package br.com.ifba.material.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Visão resumida de uma parte instrumental, usada dentro da resposta da partitura.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParteInstrumentalResumoResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Voz da parte. */
    @JsonProperty(value = "voz")
    private String voz;

    /** Naipe. */
    @JsonProperty(value = "naipe")
    private String naipe;

    /** Nome do arquivo PDF; {@code null} se ainda não foi enviado. */
    @JsonProperty(value = "arquivo")
    private String arquivo;

    /** Se os alunos podem abrir esta parte para estudar. */
    @JsonProperty(value = "liberadaParaAlunos")
    private Boolean liberadaParaAlunos;
}
