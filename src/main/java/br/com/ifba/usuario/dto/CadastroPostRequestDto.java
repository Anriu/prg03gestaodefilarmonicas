package br.com.ifba.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para a pessoa pedir uma conta pelo site.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CadastroPostRequestDto {

    /** Nome completo. */
    @NotBlank(message = "Informe seu nome.")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "nome")
    private String nome;

    /** E-mail, que será o login. */
    @NotBlank(message = "Informe seu e-mail.")
    @Email(message = "Informe um e-mail válido.")
    @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "login")
    private String login;

    /** Senha escolhida. */
    @NotBlank(message = "Escolha uma senha.")
    @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres.")
    @JsonProperty(value = "senha")
    private String senha;
}
