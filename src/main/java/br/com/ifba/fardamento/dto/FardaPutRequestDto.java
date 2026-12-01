package br.com.ifba.fardamento.dto;

import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para atualizar uma farda (PUT).
 * Contém os mesmos campos do {@link FardaPostRequestDto} e o {@code id} do registro a alterar.
 *
 * @author anriu
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class FardaPutRequestDto extends FardaPostRequestDto {

    /** ID do registro que será atualizado. */
    @NotNull(message = "O id é obrigatório para atualizar.")
    @JsonProperty(value = "id")
    private Long id;
}
