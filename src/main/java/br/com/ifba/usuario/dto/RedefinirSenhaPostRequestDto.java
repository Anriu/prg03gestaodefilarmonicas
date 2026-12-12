package br.com.ifba.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para criar a senha nova a partir do código recebido por e-mail.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RedefinirSenhaPostRequestDto {

    /** Código que veio no link do e-mail. */
    @NotBlank(message = "O código de recuperação é obrigatório.")
    @JsonProperty(value = "token")
    private String token;

    /** Nova senha. */
    @NotBlank(message = "A nova senha é obrigatória.")
    @Size(min = 6, max = 72, message = "A nova senha deve ter entre 6 e 72 caracteres.")
    @JsonProperty(value = "novaSenha")
    private String novaSenha;
}
