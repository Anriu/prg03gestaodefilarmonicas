package br.com.ifba.teoria.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Respostas do aluno ao exercício de uma lição, na ordem das questões.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RespostasPostRequestDto {

    /** Posição escolhida em cada questão (começa em 0); {@code null} para questão em branco. */
    @NotNull(message = "Envie a lista de respostas.")
    @JsonProperty(value = "respostas")
    private List<Integer> respostas;
}
