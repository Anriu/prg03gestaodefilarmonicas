package br.com.ifba.apresentacao.dto;

import br.com.ifba.material.dto.PartituraResumoResponseDto;
import br.com.ifba.pessoa.dto.PessoaResumoResponseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma apresentação.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApresentacaoGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Data da apresentação. */
    @JsonProperty(value = "data")
    private LocalDate data;

    /** Horário de início. */
    @JsonProperty(value = "horario")
    private LocalTime horario;

    /** Local. */
    @JsonProperty(value = "local")
    private String local;

    /** Descrição livre. */
    @JsonProperty(value = "descricao")
    private String descricao;

    /** Músicos que tocam (resumo). */
    @JsonProperty(value = "musicos")
    private List<PessoaResumoResponseDto> musicos;

    /** Músicas tocadas (resumo). */
    @JsonProperty(value = "repertorio")
    private List<PartituraResumoResponseDto> repertorio;
}
