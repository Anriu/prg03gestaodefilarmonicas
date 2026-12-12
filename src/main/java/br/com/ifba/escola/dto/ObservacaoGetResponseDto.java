package br.com.ifba.escola.dto;

import br.com.ifba.escola.entity.TipoObservacao;
import br.com.ifba.pessoa.dto.PessoaResumoResponseDto;
import br.com.ifba.usuario.dto.UsuarioResumoResponseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma observação.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ObservacaoGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Aluno observado (resumo). */
    @JsonProperty(value = "aluno")
    private PessoaResumoResponseDto aluno;

    /** Quem escreveu (resumo, sem senha). */
    @JsonProperty(value = "autor")
    private UsuarioResumoResponseDto autor;

    /** Dia a que se refere. */
    @JsonProperty(value = "data")
    private LocalDate data;

    /** Assunto. */
    @JsonProperty(value = "tipo")
    private TipoObservacao tipo;

    /** Texto. */
    @JsonProperty(value = "texto")
    private String texto;
}
