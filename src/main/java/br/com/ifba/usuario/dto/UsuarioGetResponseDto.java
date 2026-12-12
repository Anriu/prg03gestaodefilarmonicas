package br.com.ifba.usuario.dto;

import br.com.ifba.pessoa.dto.PessoaResumoResponseDto;
import br.com.ifba.usuario.entity.Perfil;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de um usuário. A senha nunca sai da API.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** E-mail de login. */
    @JsonProperty(value = "login")
    private String login;

    /** Perfil de acesso. */
    @JsonProperty(value = "perfil")
    private Perfil perfil;

    /** Se o usuário pode entrar. */
    @JsonProperty(value = "ativo")
    private Boolean ativo;

    /** Pessoa ligada ao usuário (resumo); {@code null} para administrador. */
    @JsonProperty(value = "pessoa")
    private PessoaResumoResponseDto pessoa;
}
