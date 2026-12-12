package br.com.ifba.usuario.dto;

import br.com.ifba.usuario.entity.Perfil;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída do login: o token JWT e os dados básicos de quem entrou.
 * O token vai no cabeçalho {@code Authorization: Bearer <token>} das próximas requisições.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TokenGetResponseDto {

    /** Token JWT. */
    @JsonProperty(value = "token")
    private String token;

    /** Tipo do token (sempre "Bearer"). */
    @JsonProperty(value = "tipo")
    private String tipo;

    /** Momento em que o token expira. */
    @JsonProperty(value = "expiraEm")
    private Instant expiraEm;

    /** ID do usuário. */
    @JsonProperty(value = "usuarioId")
    private Long usuarioId;

    /** Perfil de acesso. */
    @JsonProperty(value = "perfil")
    private Perfil perfil;

    /** ID da pessoa ligada ao usuário; {@code null} para administrador. */
    @JsonProperty(value = "pessoaId")
    private Long pessoaId;
}
