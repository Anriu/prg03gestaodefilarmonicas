package br.com.ifba.instrumento.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para atualizar um instrumento (PUT).
 * Contém os mesmos campos do {@link InstrumentoPostRequestDto} e o {@code id} do registro a alterar.
 *
 * @author anriu
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class InstrumentoPutRequestDto extends InstrumentoPostRequestDto {

    /** ID do registro que será atualizado. */
    @JsonProperty(value = "id")
    private Long id;
}
