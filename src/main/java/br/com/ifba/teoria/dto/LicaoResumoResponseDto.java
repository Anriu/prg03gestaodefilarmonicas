package br.com.ifba.teoria.dto;

import br.com.ifba.teoria.entity.NivelLicao;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Visão resumida de uma lição, usada na trilha e dentro de outras respostas.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LicaoResumoResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Posição na trilha. */
    @JsonProperty(value = "ordem")
    private Integer ordem;

    /** Título. */
    @JsonProperty(value = "titulo")
    private String titulo;

    /** Nível. */
    @JsonProperty(value = "nivel")
    private NivelLicao nivel;

    /** Tempo estimado de leitura. */
    @JsonProperty(value = "minutosLeitura")
    private Integer minutosLeitura;
}
