package br.com.ifba.escola.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para registrar ou corrigir a chamada de uma aula (PUT).
 * Alunos que já estavam na chamada têm a situação substituída; os demais são acrescentados.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChamadaPutRequestDto {

    /** Situação de cada aluno. */
    @NotEmpty(message = "Informe ao menos um aluno na chamada.")
    @Valid
    @JsonProperty(value = "presencas")
    private List<PresencaPostRequestDto> presencas;
}
