package br.com.ifba.pessoa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para atualizar uma pessoa (PUT).
 * Contém os mesmos campos do {@link PessoaPostRequestDto} e o {@code id} do registro a alterar.
 *
 * @author anriu
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class PessoaPutRequestDto extends PessoaPostRequestDto {

    /** ID do registro que será atualizado. */
    @JsonProperty(value = "id")
    private Long id;
}
