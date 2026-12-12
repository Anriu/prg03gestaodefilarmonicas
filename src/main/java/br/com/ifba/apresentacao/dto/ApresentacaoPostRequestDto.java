package br.com.ifba.apresentacao.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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
 * DTO de entrada para cadastrar uma apresentação (POST).
 * Músicos e partituras chegam pelos IDs e são resolvidos no Service.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApresentacaoPostRequestDto {

    /** Data da apresentação (AAAA-MM-DD). */
    @NotNull(message = "A data da apresentação é obrigatória.")
    @JsonProperty(value = "data")
    private LocalDate data;

    /** Horário de início (HH:mm). */
    @JsonProperty(value = "horario")
    private LocalTime horario;

    /** Local da apresentação. */
    @NotBlank(message = "O local da apresentação é obrigatório.")
    @Size(max = 255, message = "O local deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "local")
    private String local;

    /** Descrição livre (evento, contratante, observações). */
    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres.")
    @JsonProperty(value = "descricao")
    private String descricao;

    /** IDs dos músicos que tocam na apresentação. */
    @JsonProperty(value = "musicoIds")
    private List<Long> musicoIds;

    /** IDs das partituras do repertório, na ordem de execução. */
    @JsonProperty(value = "partituraIds")
    private List<Long> partituraIds;
}
