package br.com.ifba.opiniao.dto;

import br.com.ifba.opiniao.entity.TipoOpiniao;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para o aluno enviar uma opinião (POST).
 * O autor não vem no corpo: é o aluno logado, ou ninguém se {@code anonima} for verdadeiro.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OpiniaoPostRequestDto {

    /** SUGESTAO, RECLAMACAO, ELOGIO ou AVALIACAO_REPERTORIO. */
    @NotNull(message = "O tipo da opinião é obrigatório.")
    @JsonProperty(value = "tipo")
    private TipoOpiniao tipo;

    /** Texto da opinião. */
    @NotBlank(message = "O texto da opinião é obrigatório.")
    @Size(max = 1000, message = "A opinião deve ter no máximo 1000 caracteres.")
    @JsonProperty(value = "texto")
    private String texto;

    /** Nota de 1 a 5 (obrigatória na avaliação de repertório). */
    @Min(value = 1, message = "A nota vai de 1 a 5.")
    @Max(value = 5, message = "A nota vai de 1 a 5.")
    @JsonProperty(value = "nota")
    private Integer nota;

    /** ID da música avaliada (obrigatório na avaliação de repertório). */
    @JsonProperty(value = "partituraId")
    private Long partituraId;

    /** Enviar sem identificar o aluno. */
    @JsonProperty(value = "anonima")
    private Boolean anonima;
}
