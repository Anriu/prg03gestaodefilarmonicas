package br.com.ifba.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para pedir o link de recuperação de senha.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EsqueciSenhaPostRequestDto {

    /** E-mail (login) da conta. */
    @NotBlank(message = "Informe o e-mail.")
    @Email(message = "Informe um e-mail válido.")
    @JsonProperty(value = "login")
    private String login;
}
