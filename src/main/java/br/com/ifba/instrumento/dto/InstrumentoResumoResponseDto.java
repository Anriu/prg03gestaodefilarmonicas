package br.com.ifba.instrumento.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Visão resumida de um instrumento, usada dentro de outras respostas (aluno, partitura).
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class InstrumentoResumoResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Nome do instrumento. */
    @JsonProperty(value = "nome")
    private String nome;

    /** Família do instrumento. */
    @JsonProperty(value = "tipo")
    private String tipo;
}
