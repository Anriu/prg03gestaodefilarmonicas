package br.com.ifba.escola.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Item do plano de aula, usado tanto na entrada quanto na saída.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AtividadeAulaDto {

    /** O que será feito. */
    @NotBlank(message = "A descrição da atividade é obrigatória.")
    @Size(max = 255, message = "A descrição da atividade deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "descricao")
    private String descricao;

    /** Tempo previsto, em minutos. */
    @Min(value = 1, message = "O tempo da atividade deve ser de pelo menos 1 minuto.")
    @JsonProperty(value = "minutos")
    private Integer minutos;

    /** Se a atividade já foi feita. */
    @JsonProperty(value = "concluida")
    private Boolean concluida;
}
