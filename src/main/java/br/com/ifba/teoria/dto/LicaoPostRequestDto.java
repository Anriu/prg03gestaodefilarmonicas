package br.com.ifba.teoria.dto;

import br.com.ifba.teoria.entity.NivelLicao;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar uma lição de teoria (POST).
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LicaoPostRequestDto {

    /** Posição na trilha (1, 2, 3...). */
    @NotNull(message = "A ordem da lição é obrigatória.")
    @Min(value = 1, message = "A ordem começa em 1.")
    @JsonProperty(value = "ordem")
    private Integer ordem;

    /** Título. */
    @NotBlank(message = "O título da lição é obrigatório.")
    @Size(max = 255, message = "O título deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "titulo")
    private String titulo;

    /** INICIANTE, BASICO ou INTERMEDIARIO. */
    @NotNull(message = "O nível da lição é obrigatório.")
    @JsonProperty(value = "nivel")
    private NivelLicao nivel;

    /** Tempo estimado de leitura, em minutos. */
    @Min(value = 1, message = "O tempo de leitura deve ser de pelo menos 1 minuto.")
    @JsonProperty(value = "minutosLeitura")
    private Integer minutosLeitura;

    /** Texto da lição. */
    @NotBlank(message = "O conteúdo da lição é obrigatório.")
    @Size(max = 10000, message = "O conteúdo deve ter no máximo 10000 caracteres.")
    @JsonProperty(value = "conteudo")
    private String conteudo;

    /** Se já aparece na trilha pública (padrão: não). */
    @JsonProperty(value = "publicada")
    private Boolean publicada;
}
