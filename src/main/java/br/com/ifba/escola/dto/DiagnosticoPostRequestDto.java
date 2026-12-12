package br.com.ifba.escola.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para registrar um diagnóstico do aluno (POST).
 * O avaliador não vem no corpo: é sempre o usuário logado.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DiagnosticoPostRequestDto {

    /** ID do aluno avaliado. */
    @NotNull(message = "O aluno (alunoId) é obrigatório.")
    @JsonProperty(value = "alunoId")
    private Long alunoId;

    /** Dia da avaliação; sem data, usa a de hoje. */
    @JsonProperty(value = "data")
    private LocalDate data;

    /** Leitura de partitura (1 a 5). */
    @NotNull(message = "A nota de leitura de partitura é obrigatória.")
    @Min(value = 1, message = "A nota de leitura de partitura vai de 1 a 5.")
    @Max(value = 5, message = "A nota de leitura de partitura vai de 1 a 5.")
    @JsonProperty(value = "leitura")
    private Integer leitura;

    /** Ritmo (1 a 5). */
    @NotNull(message = "A nota de ritmo é obrigatória.")
    @Min(value = 1, message = "A nota de ritmo vai de 1 a 5.")
    @Max(value = 5, message = "A nota de ritmo vai de 1 a 5.")
    @JsonProperty(value = "ritmo")
    private Integer ritmo;

    /** Afinação (1 a 5). */
    @NotNull(message = "A nota de afinação é obrigatória.")
    @Min(value = 1, message = "A nota de afinação vai de 1 a 5.")
    @Max(value = 5, message = "A nota de afinação vai de 1 a 5.")
    @JsonProperty(value = "afinacao")
    private Integer afinacao;

    /** Sonoridade (1 a 5). */
    @NotNull(message = "A nota de sonoridade é obrigatória.")
    @Min(value = 1, message = "A nota de sonoridade vai de 1 a 5.")
    @Max(value = 5, message = "A nota de sonoridade vai de 1 a 5.")
    @JsonProperty(value = "sonoridade")
    private Integer sonoridade;

    /** Postura e respiração (1 a 5). */
    @NotNull(message = "A nota de postura e respiração é obrigatória.")
    @Min(value = 1, message = "A nota de postura e respiração vai de 1 a 5.")
    @Max(value = 5, message = "A nota de postura e respiração vai de 1 a 5.")
    @JsonProperty(value = "postura")
    private Integer postura;

    /** Disciplina e frequência (1 a 5). */
    @NotNull(message = "A nota de disciplina e frequência é obrigatória.")
    @Min(value = 1, message = "A nota de disciplina e frequência vai de 1 a 5.")
    @Max(value = 5, message = "A nota de disciplina e frequência vai de 1 a 5.")
    @JsonProperty(value = "disciplina")
    private Integer disciplina;

    /** O que o aluno deve trabalhar em seguida. */
    @Size(max = 1000, message = "Os próximos passos devem ter no máximo 1000 caracteres.")
    @JsonProperty(value = "proximosPassos")
    private String proximosPassos;

    /** Se o aluno está pronto para tocar com a banda. */
    @JsonProperty(value = "prontoParaBanda")
    private Boolean prontoParaBanda;
}
