package br.com.ifba.escola.dto;

import br.com.ifba.pessoa.dto.PessoaResumoResponseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma aula (sem a chamada, que tem rota própria).
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AulaGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Monitor que dá a aula (resumo). */
    @JsonProperty(value = "monitor")
    private PessoaResumoResponseDto monitor;

    /** Título curto. */
    @JsonProperty(value = "titulo")
    private String titulo;

    /** Dia da aula. */
    @JsonProperty(value = "data")
    private LocalDate data;

    /** Horário de início. */
    @JsonProperty(value = "horarioInicio")
    private LocalTime horarioInicio;

    /** Horário de término. */
    @JsonProperty(value = "horarioFim")
    private LocalTime horarioFim;

    /** Objetivo da aula. */
    @JsonProperty(value = "objetivo")
    private String objetivo;

    /** Material de apoio. */
    @JsonProperty(value = "materialApoio")
    private String materialApoio;

    /** Plano da aula. */
    @JsonProperty(value = "atividades")
    private List<AtividadeAulaDto> atividades;

    /** Observação geral sobre a turma. */
    @JsonProperty(value = "observacaoGeral")
    private String observacaoGeral;
}
