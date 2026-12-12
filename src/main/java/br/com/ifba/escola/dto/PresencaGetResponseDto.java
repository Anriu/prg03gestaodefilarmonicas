package br.com.ifba.escola.dto;

import br.com.ifba.escola.entity.SituacaoPresenca;
import br.com.ifba.pessoa.dto.PessoaResumoResponseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de um registro da chamada.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PresencaGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Aluno (resumo). */
    @JsonProperty(value = "aluno")
    private PessoaResumoResponseDto aluno;

    /** PRESENTE, FALTA ou JUSTIFICADA. */
    @JsonProperty(value = "situacao")
    private SituacaoPresenca situacao;

    /** Motivo da falta justificada. */
    @JsonProperty(value = "justificativa")
    private String justificativa;
}
