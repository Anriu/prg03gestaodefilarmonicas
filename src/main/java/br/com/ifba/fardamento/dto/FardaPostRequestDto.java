package br.com.ifba.fardamento.dto;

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
    @JsonProperty(value = "nome")
    private String nome;

    /** Modelo (MASCULINA ou FEMININA). */
    @JsonProperty(value = "tipoFarda")
    private TipoFarda tipoFarda;

    /** IDs das peças que compõem a farda. */
    @JsonProperty(value = "pecaIds")
    private List<Long> pecaIds;
}
