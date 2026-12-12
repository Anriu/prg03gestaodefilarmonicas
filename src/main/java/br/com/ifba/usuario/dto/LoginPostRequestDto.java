package br.com.ifba.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada do login.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginPostRequestDto {

    /** E-mail de login. */
    @NotBlank(message = "O login é obrigatório.")
    @JsonProperty(value = "login")
    private String login;

    /** Senha. */
    @NotBlank(message = "A senha é obrigatória.")
    @JsonProperty(value = "senha")
    private String senha;
}
