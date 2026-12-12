package br.com.ifba.teoria.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar uma questão do exercício (POST).
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestaoPostRequestDto {

    /** ID da lição. */
    @NotNull(message = "A lição (licaoId) é obrigatória.")
    @JsonProperty(value = "licaoId")
    private Long licaoId;

    /** Posição no exercício. */
    @JsonProperty(value = "ordem")
    private Integer ordem;

    /** Pergunta. */
    @NotBlank(message = "O enunciado é obrigatório.")
    @Size(max = 500, message = "O enunciado deve ter no máximo 500 caracteres.")
    @JsonProperty(value = "enunciado")
    private String enunciado;

    /** Alternativas, na ordem (de 2 a 6). */
    @NotNull(message = "As alternativas são obrigatórias.")
    @Size(min = 2, max = 6, message = "A questão precisa ter de 2 a 6 alternativas.")
    @JsonProperty(value = "alternativas")
    private List<@NotBlank(message = "Alternativa vazia não é aceita.") String> alternativas;

    /** Posição da alternativa certa, começando em 0. */
    @NotNull(message = "A resposta correta é obrigatória.")
    @Min(value = 0, message = "A resposta correta começa em 0.")
    @JsonProperty(value = "respostaCorreta")
    private Integer respostaCorreta;

    /** Explicação mostrada depois da correção. */
    @Size(max = 500, message = "A explicação deve ter no máximo 500 caracteres.")
    @JsonProperty(value = "explicacao")
    private String explicacao;
}
