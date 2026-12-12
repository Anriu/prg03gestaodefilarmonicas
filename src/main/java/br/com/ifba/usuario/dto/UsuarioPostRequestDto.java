package br.com.ifba.usuario.dto;

import br.com.ifba.usuario.entity.Perfil;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar um usuário (POST).
 * Com {@code pessoaId}, o perfil é definido pelo tipo da pessoa (Aluno, Musico, Monitor ou Maestro).
 * Sem {@code pessoaId}, o usuário é um administrador e o perfil deve ser ADMIN.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioPostRequestDto {

    /** E-mail usado para entrar no sistema. */
    @NotBlank(message = "O login é obrigatório.")
    @Email(message = "O login deve ser um e-mail válido.")
    @Size(max = 255, message = "O login deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "login")
    private String login;

    /**
     * Senha (guardada criptografada). Obrigatória no cadastro; na atualização, se vier vazia,
     * a senha atual é mantida (a regra fica no service, porque o DTO de PUT estende este).
     */
    @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres.")
    @JsonProperty(value = "senha")
    private String senha;

    /** Perfil: ADMIN, MAESTRO, MONITOR, MUSICO ou ALUNO. Opcional quando há {@code pessoaId}. */
    @JsonProperty(value = "perfil")
    private Perfil perfil;

    /** ID da pessoa ligada ao usuário; {@code null} para administrador. */
    @JsonProperty(value = "pessoaId")
    private Long pessoaId;

    /** Se o usuário pode entrar. Se não for enviado, fica ativo. */
    @JsonProperty(value = "ativo")
    private Boolean ativo;
}
