package br.com.ifba.escola.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar uma aula (POST).
 * Quando quem cadastra é um monitor, a aula fica sempre com ele e o {@code monitorId} é ignorado.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AulaPostRequestDto {

    /** ID do monitor da aula; obrigatório só quando a administração cadastra. */
    @JsonProperty(value = "monitorId")
    private Long monitorId;

    /** Título curto. */
    @NotBlank(message = "O título da aula é obrigatório.")
    @Size(max = 255, message = "O título deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "titulo")
    private String titulo;

    /** Dia da aula (AAAA-MM-DD). */
    @NotNull(message = "A data da aula é obrigatória.")
    @JsonProperty(value = "data")
    private LocalDate data;

    /** Horário de início (HH:mm). */
    @JsonProperty(value = "horarioInicio")
    private LocalTime horarioInicio;

    /** Horário de término (HH:mm). */
    @JsonProperty(value = "horarioFim")
    private LocalTime horarioFim;

    /** Objetivo da aula. */
    @Size(max = 500, message = "O objetivo deve ter no máximo 500 caracteres.")
    @JsonProperty(value = "objetivo")
    private String objetivo;

    /** Material de apoio. */
    @Size(max = 255, message = "O material de apoio deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "materialApoio")
    private String materialApoio;

    /** Plano da aula, na ordem das atividades. */
    @Valid
    @JsonProperty(value = "atividades")
    private List<AtividadeAulaDto> atividades;

    /** Observação geral sobre a turma. */
    @Size(max = 2000, message = "A observação geral deve ter no máximo 2000 caracteres.")
    @JsonProperty(value = "observacaoGeral")
    private String observacaoGeral;
}
