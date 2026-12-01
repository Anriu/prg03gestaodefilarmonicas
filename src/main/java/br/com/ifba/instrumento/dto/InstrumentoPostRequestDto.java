package br.com.ifba.instrumento.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.instrumento.entity.Instrumento;
import br.com.ifba.instrumento.entity.InstrumentoMadeira;
import br.com.ifba.instrumento.entity.InstrumentoMetal;
import br.com.ifba.instrumento.entity.InstrumentoPercussao;
import br.com.ifba.instrumento.entity.Tonalidade;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar um instrumento (POST).
 * Um único DTO atende às três famílias: o campo {@code tipo} define a subclasse
 * e os campos que não pertencem a ela são ignorados.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class InstrumentoPostRequestDto {

    /** Família do instrumento: "Madeira", "Metal" ou "Percussão". */
    @NotBlank(message = "O tipo do instrumento é obrigatório: Madeira, Metal ou Percussão.")
    @JsonProperty(value = "tipo")
    private String tipo;

    /** Nome do instrumento. */
    @NotBlank(message = "O nome do instrumento é obrigatório.")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "nome")
    private String nome;

    /** Número de série. */
    @Size(max = 255, message = "O número de série deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "numSerie")
    private String numSerie;

    /** Marca. */
    @JsonProperty(value = "marca")
    private String marca;

    /** Modelo. */
    @JsonProperty(value = "modelo")
    private String modelo;

    /** Estado de conservação (ex.: Funcionando, Quebrado). */
    @JsonProperty(value = "estadoConservacao")
    private String estadoConservacao;

    /** Tonalidade (madeira e metal): "Dó", "Si Bemol", "Mi Bemol" ou "Fá". */
    @JsonProperty(value = "tonalidade")
    private Tonalidade tonalidade;

    /** Tipo de palheta (madeira). */
    @JsonProperty(value = "tipoPalheta")
    private String tipoPalheta;

    /** Quantidade de pistões (metal). */
    @PositiveOrZero(message = "A quantidade de pistões não pode ser negativa.")
    @JsonProperty(value = "qtdPistoes")
    private Integer qtdPistoes;

    /** Se possui rotor (metal). Se não for enviado, fica false. */
    @JsonProperty(value = "possuiRotor")
    private Boolean possuiRotor;

    /** Tipo de pele (percussão). */
    @JsonProperty(value = "tipoPele")
    private String tipoPele;

    /** Tipo de baqueta (percussão). */
    @JsonProperty(value = "tipoBaqueta")
    private String tipoBaqueta;

    /**
     * Define qual subclasse de {@link Instrumento} será criada a partir do campo {@code tipo}.
     * Necessário porque o ObjectMapperUtil não consegue instanciar a classe abstrata {@link Instrumento}.
     *
     * @return subclasse correspondente ao tipo informado.
     * @throws BusinessException se o tipo não for informado ou for inválido.
     */
    public Class<? extends Instrumento> classeEntidade() {
        if (tipo == null) {
            throw new BusinessException("O tipo do instrumento é obrigatório: Madeira, Metal ou Percussão.");
        }
        return switch (tipo) {
            case "Madeira" -> InstrumentoMadeira.class;
            case "Metal" -> InstrumentoMetal.class;
            case "Percussão" -> InstrumentoPercussao.class;
            default -> throw new BusinessException(
                    "Tipo de instrumento inválido: " + tipo + ". Use Madeira, Metal ou Percussão.");
        };
    }
}
