package br.com.ifba.fardamento.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import br.com.ifba.fardamento.entity.TipoFarda;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar uma farda (POST).
 * As peças chegam apenas pelos IDs e são resolvidas no Service.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FardaPostRequestDto {

    /** Nome do conjunto. */
    @NotBlank(message = "O nome da farda é obrigatório.")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "nome")
    private String nome;

    /** Modelo (MASCULINA ou FEMININA). */
    @JsonProperty(value = "tipoFarda")
    private TipoFarda tipoFarda;

    /** IDs das peças que compõem a farda. */
    @JsonProperty(value = "pecaIds")
    private List<Long> pecaIds;
}
