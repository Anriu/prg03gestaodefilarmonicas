package br.com.ifba.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para atualizar um usuário (PUT).
 * Estende o {@link UsuarioPostRequestDto} e acrescenta o {@code id}. A senha enviada substitui a atual; vazia, a atual é mantida.
 *
 * @author anriu
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class UsuarioPutRequestDto extends UsuarioPostRequestDto {

    /** ID do registro que será atualizado. */
    @NotNull(message = "O id é obrigatório para atualizar.")
    @JsonProperty(value = "id")
    private Long id;
}
