package br.com.ifba.opiniao.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para a equipe responder uma opinião (PUT).
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RespostaOpiniaoPutRequestDto {

    /** Texto da resposta. */
    @NotBlank(message = "A resposta é obrigatória.")
    @Size(max = 1000, message = "A resposta deve ter no máximo 1000 caracteres.")
    @JsonProperty(value = "resposta")
    private String resposta;
}
