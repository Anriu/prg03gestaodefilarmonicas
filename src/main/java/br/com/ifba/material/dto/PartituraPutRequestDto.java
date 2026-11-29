package br.com.ifba.material.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para atualizar uma partitura (PUT).
 * Contém os mesmos campos do {@link PartituraPostRequestDto} e o {@code id} do registro a alterar.
 *
 * @author anriu
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class PartituraPutRequestDto extends PartituraPostRequestDto {

    /** ID do registro que será atualizado. */
    @JsonProperty(value = "id")
    private Long id;
}
