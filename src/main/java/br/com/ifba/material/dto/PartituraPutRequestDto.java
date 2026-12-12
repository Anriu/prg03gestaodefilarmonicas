package br.com.ifba.material.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para atualizar uma partitura (PUT).
 * Estende o {@link PartituraPostRequestDto} e acrescenta o {@code id}.
 * A grade do maestro já enviada é mantida.
 *
 * @author anriu
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class PartituraPutRequestDto extends PartituraPostRequestDto {

    /** ID do registro que será atualizado. */
    @NotNull(message = "O id é obrigatório para atualizar.")
    @JsonProperty(value = "id")
    private Long id;
}
