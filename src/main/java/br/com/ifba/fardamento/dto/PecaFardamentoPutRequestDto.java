package br.com.ifba.fardamento.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para atualizar uma peça de fardamento (PUT).
 * Contém os mesmos campos do {@link PecaFardamentoPostRequestDto} e o {@code id} do registro a alterar.
 *
 * @author anriu
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class PecaFardamentoPutRequestDto extends PecaFardamentoPostRequestDto {

    /** ID do registro que será atualizado. */
    @JsonProperty(value = "id")
    private Long id;
}
