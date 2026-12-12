package br.com.ifba.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para aprovar um pedido de cadastro, ligando-o a uma pessoa já cadastrada.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AprovarCadastroPutRequestDto {

    /** Pessoa que receberá o login; o perfil vem do tipo dela. */
    @NotNull(message = "Escolha a pessoa ligada a esta conta.")
    @JsonProperty(value = "pessoaId")
    private Long pessoaId;
}
