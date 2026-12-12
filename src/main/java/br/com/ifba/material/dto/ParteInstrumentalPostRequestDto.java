package br.com.ifba.material.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar uma parte instrumental (POST).
 * O PDF da parte é enviado depois, pela rota {@code /partesinstrumentais/uploadarquivo/{id}}.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParteInstrumentalPostRequestDto {

    /** ID da partitura a que a parte pertence. */
    @NotNull(message = "A partitura (partituraId) é obrigatória.")
    @JsonProperty(value = "partituraId")
    private Long partituraId;

    /** Voz da parte (ex.: "Clarinete 1", "Trompete 2", "Bombo"). */
    @NotBlank(message = "A voz da parte é obrigatória.")
    @Size(max = 100, message = "A voz deve ter no máximo 100 caracteres.")
    @JsonProperty(value = "voz")
    private String voz;

    /** Naipe que recebe a parte (ex.: Clarinetes, Trompetes, Percussão). */
    @Size(max = 100, message = "O naipe deve ter no máximo 100 caracteres.")
    @JsonProperty(value = "naipe")
    private String naipe;

    /** Página inicial da parte, quando o PDF tem a obra inteira; {@code null} se o PDF é só desta parte. */
    @Positive(message = "A página inicial deve ser maior que zero.")
    @JsonProperty(value = "paginaInicial")
    private Integer paginaInicial;

    /** Página final da parte, quando o PDF tem a obra inteira. */
    @Positive(message = "A página final deve ser maior que zero.")
    @JsonProperty(value = "paginaFinal")
    private Integer paginaFinal;
}
