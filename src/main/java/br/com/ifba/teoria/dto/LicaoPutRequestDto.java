package br.com.ifba.teoria.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para atualizar uma lição (PUT). Estende o {@link LicaoPostRequestDto} e acrescenta o {@code id}.
 *
 * @author anriu
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class LicaoPutRequestDto extends LicaoPostRequestDto {

    /** ID do registro que será atualizado. */
    @NotNull(message = "O id é obrigatório para atualizar.")
    @JsonProperty(value = "id")
    private Long id;
}
