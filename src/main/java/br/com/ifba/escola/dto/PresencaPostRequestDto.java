package br.com.ifba.escola.dto;

import br.com.ifba.escola.entity.SituacaoPresenca;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Situação de um aluno na chamada, dentro do {@link ChamadaPutRequestDto}.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PresencaPostRequestDto {

    /** ID do aluno. */
    @NotNull(message = "O aluno da chamada (alunoId) é obrigatório.")
    @JsonProperty(value = "alunoId")
    private Long alunoId;

    /** PRESENTE, FALTA ou JUSTIFICADA. */
    @NotNull(message = "A situação do aluno na chamada é obrigatória.")
    @JsonProperty(value = "situacao")
    private SituacaoPresenca situacao;

    /** Motivo da falta justificada. */
    @Size(max = 255, message = "A justificativa deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "justificativa")
    private String justificativa;
}
