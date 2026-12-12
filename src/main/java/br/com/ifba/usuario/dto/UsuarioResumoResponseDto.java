package br.com.ifba.usuario.dto;

import br.com.ifba.usuario.entity.Perfil;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Visão resumida de um usuário, usada dentro de outras respostas (autor de uma observação,
 * avaliador de um diagnóstico). Nunca leva a senha.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioResumoResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** E-mail de login. */
    @JsonProperty(value = "login")
    private String login;

    /** Perfil de acesso. */
    @JsonProperty(value = "perfil")
    private Perfil perfil;
}
