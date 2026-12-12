package br.com.ifba.acessorio.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para atualizar uma entrega de material (PUT).
 * Estende o {@link EntregaMaterialPostRequestDto} e acrescenta o {@code id}.
 * O estoque é corrigido: a quantidade antiga volta e a nova é descontada.
 *
 * @author anriu
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class EntregaMaterialPutRequestDto extends EntregaMaterialPostRequestDto {

    /** ID do registro que será atualizado. */
    @NotNull(message = "O id é obrigatório para atualizar.")
    @JsonProperty(value = "id")
    private Long id;
}
