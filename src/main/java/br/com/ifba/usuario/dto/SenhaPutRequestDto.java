package br.com.ifba.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para o usuário trocar a própria senha.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SenhaPutRequestDto {

    /** Senha atual, para confirmar. */
    @NotBlank(message = "A senha atual é obrigatória.")
    @JsonProperty(value = "senhaAtual")
    private String senhaAtual;

    /** Nova senha. */
    @NotBlank(message = "A nova senha é obrigatória.")
    @Size(min = 6, max = 72, message = "A nova senha deve ter entre 6 e 72 caracteres.")
    @JsonProperty(value = "novaSenha")
    private String novaSenha;
}
