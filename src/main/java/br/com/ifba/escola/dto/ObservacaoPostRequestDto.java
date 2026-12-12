package br.com.ifba.escola.dto;

import br.com.ifba.escola.entity.TipoObservacao;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para registrar uma observação sobre um aluno (POST).
 * O autor não vem no corpo: é sempre o usuário logado.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ObservacaoPostRequestDto {

    /** ID do aluno observado. */
    @NotNull(message = "O aluno (alunoId) é obrigatório.")
    @JsonProperty(value = "alunoId")
    private Long alunoId;

    /** Dia a que se refere; sem data, usa a de hoje. */
    @JsonProperty(value = "data")
    private LocalDate data;

    /** AULA, COMPORTAMENTO, MATERIAL ou OUTRO. */
    @NotNull(message = "O tipo da observação é obrigatório.")
    @JsonProperty(value = "tipo")
    private TipoObservacao tipo;

    /** Texto da observação. */
    @NotBlank(message = "O texto da observação é obrigatório.")
    @Size(max = 1000, message = "A observação deve ter no máximo 1000 caracteres.")
    @JsonProperty(value = "texto")
    private String texto;
}
