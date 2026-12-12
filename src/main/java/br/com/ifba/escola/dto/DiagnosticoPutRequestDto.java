package br.com.ifba.escola.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para atualizar um registro de Diagnostico (PUT).
 * Estende o {@link DiagnosticoPostRequestDto} e acrescenta o {@code id}.
 *
 * @author anriu
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class DiagnosticoPutRequestDto extends DiagnosticoPostRequestDto {

    /** ID do registro que será atualizado. */
    @NotNull(message = "O id é obrigatório para atualizar.")
    @JsonProperty(value = "id")
    private Long id;
}
