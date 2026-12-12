package br.com.ifba.escola.dto;

import br.com.ifba.pessoa.dto.PessoaResumoResponseDto;
import br.com.ifba.usuario.dto.UsuarioResumoResponseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de um diagnóstico.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DiagnosticoGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Aluno avaliado (resumo). */
    @JsonProperty(value = "aluno")
    private PessoaResumoResponseDto aluno;

    /** Quem avaliou (resumo, sem senha). */
    @JsonProperty(value = "avaliador")
    private UsuarioResumoResponseDto avaliador;

    /** Dia da avaliação. */
    @JsonProperty(value = "data")
    private LocalDate data;

    /** Leitura de partitura (1 a 5). */
    @JsonProperty(value = "leitura")
    private Integer leitura;

    /** Ritmo (1 a 5). */
    @JsonProperty(value = "ritmo")
    private Integer ritmo;

    /** Afinação (1 a 5). */
    @JsonProperty(value = "afinacao")
    private Integer afinacao;

    /** Sonoridade (1 a 5). */
    @JsonProperty(value = "sonoridade")
    private Integer sonoridade;

    /** Postura e respiração (1 a 5). */
    @JsonProperty(value = "postura")
    private Integer postura;

    /** Disciplina e frequência (1 a 5). */
    @JsonProperty(value = "disciplina")
    private Integer disciplina;

    /** O que o aluno deve trabalhar em seguida. */
    @JsonProperty(value = "proximosPassos")
    private String proximosPassos;

    /** Se o aluno está pronto para tocar com a banda. */
    @JsonProperty(value = "prontoParaBanda")
    private Boolean prontoParaBanda;
}
