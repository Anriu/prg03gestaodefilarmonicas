package br.com.ifba.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de um pedido de cadastro (sem a senha).
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PedidoCadastroGetResponseDto {

    /** ID do pedido. */
    @JsonProperty(value = "id")
    private Long id;

    /** Nome informado. */
    @JsonProperty(value = "nome")
    private String nome;

    /** E-mail informado. */
    @JsonProperty(value = "login")
    private String login;

    /** Quando o pedido foi feito. */
    @JsonProperty(value = "criadoEm")
    private LocalDateTime criadoEm;
}
