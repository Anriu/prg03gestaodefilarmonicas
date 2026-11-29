package br.com.ifba.pessoa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Visão resumida de uma pessoa, usada dentro de outras respostas (monitor do aluno, músico da entrega).
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PessoaResumoResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Nome completo. */
    @JsonProperty(value = "nome")
    private String nome;

    /** Tipo da pessoa. */
    @JsonProperty(value = "tipo")
    private String tipo;
}
