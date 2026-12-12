package br.com.ifba.teoria.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Questão como aparece para quem vai responder: sem o gabarito e sem a explicação.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestaoPublicaResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Posição no exercício. */
    @JsonProperty(value = "ordem")
    private Integer ordem;

    /** Pergunta. */
    @JsonProperty(value = "enunciado")
    private String enunciado;

    /** Alternativas, na ordem. */
    @JsonProperty(value = "alternativas")
    private List<String> alternativas;
}
