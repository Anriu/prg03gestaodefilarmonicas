package br.com.ifba.material.dto;

import br.com.ifba.material.entity.TipoMusica;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar uma partitura do acervo (POST).
 * A grade do maestro é enviada depois, em PDF, pela rota {@code /partituras/uploadgrade/{id}}.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PartituraPostRequestDto {

    /** Nome (título) da obra. */
    @NotBlank(message = "O nome da partitura é obrigatório.")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "nome")
    private String nome;

    /** Compositor (autor) da obra. */
    @Size(max = 255, message = "O compositor deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "compositor")
    private String compositor;

    /** Arranjador. */
    @Size(max = 255, message = "O arranjador deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "arranjador")
    private String arranjador;

    /** Ano de publicação (ex.: 1952). */
    @Min(value = 1000, message = "O ano de publicação deve ter 4 dígitos.")
    @Max(value = 2100, message = "O ano de publicação é inválido.")
    @JsonProperty(value = "anoPublicacao")
    private Integer anoPublicacao;

    /** Estilo (ex.: Dobrado, Marcha, Frevo). */
    @JsonProperty(value = "estilo")
    private String estilo;

    /** Formato da obra: MUSICA_UNICA, POT_POURRI, MEDLEY ou FANTASIA. */
    @JsonProperty(value = "tipo")
    private TipoMusica tipo;
}
