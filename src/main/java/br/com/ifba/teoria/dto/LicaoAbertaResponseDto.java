package br.com.ifba.teoria.dto;

import br.com.ifba.teoria.entity.NivelLicao;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lição aberta na área pública: o conteúdo e as questões do exercício, sem gabarito.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LicaoAbertaResponseDto {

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

    /** Texto da lição. */
    @JsonProperty(value = "conteudo")
    private String conteudo;

    /** Questões do exercício, sem gabarito. */
    @JsonProperty(value = "questoes")
    private List<QuestaoPublicaResponseDto> questoes;
}
