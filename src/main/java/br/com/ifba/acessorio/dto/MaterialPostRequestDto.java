package br.com.ifba.acessorio.dto;

import br.com.ifba.acessorio.entity.Baqueta;
import br.com.ifba.acessorio.entity.Bocal;
import br.com.ifba.acessorio.entity.Material;
import br.com.ifba.acessorio.entity.OleoLubrificante;
import br.com.ifba.acessorio.entity.Palheta;
import br.com.ifba.acessorio.entity.Pele;
import br.com.ifba.infrastructure.exception.BusinessException;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar um material avulso (POST).
 * Um único DTO atende aos cinco tipos: o campo {@code tipo} define a subclasse
 * e os campos que não pertencem a ela são ignorados.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MaterialPostRequestDto {

    /** Tipo do material: "Palheta", "OleoLubrificante", "Baqueta", "Pele" ou "Bocal". */
    @NotBlank(message = "O tipo do material é obrigatório: Palheta, OleoLubrificante, Baqueta, Pele ou Bocal.")
    @JsonProperty(value = "tipo")
    private String tipo;

    /** Marca. */
    @Size(max = 255, message = "A marca deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "marca")
    private String marca;

    /** Modelo. */
    @Size(max = 255, message = "O modelo deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "modelo")
    private String modelo;

    /** Quantidade em estoque. Se não for enviada, fica 0. */
    @PositiveOrZero(message = "A quantidade em estoque não pode ser negativa.")
    @JsonProperty(value = "quantidadeEstoque")
    private Integer quantidadeEstoque;

    /** Tipo da palheta: simples ou dupla (palheta). */
    @JsonProperty(value = "tipoPalheta")
    private String tipoPalheta;

    /** Numeração ou dureza da palheta (ex.: 2.5) (palheta). */
    @JsonProperty(value = "numeracao")
    private String numeracao;

    /** Instrumento para o qual o item serve (palheta e bocal). */
    @JsonProperty(value = "instrumentoIndicado")
    private String instrumentoIndicado;

    /** Uso do óleo: pistão, rotor ou vara (óleo). */
    @JsonProperty(value = "tipoOleo")
    private String tipoOleo;

    /** Volume do frasco em ml (óleo). */
    @Positive(message = "O volume deve ser maior que zero.")
    @JsonProperty(value = "volumeMl")
    private Integer volumeMl;

    /** Tipo da baqueta (ex.: caixa, bumbo, prato) (baqueta). */
    @JsonProperty(value = "tipoBaqueta")
    private String tipoBaqueta;

    /** Tipo da pele (ex.: animal, sintética) (pele). */
    @JsonProperty(value = "tipoPele")
    private String tipoPele;

    /** Diâmetro da pele (ex.: 14") (pele). */
    @JsonProperty(value = "diametro")
    private String diametro;

    /** Tamanho do bocal (ex.: 7C) (bocal). */
    @JsonProperty(value = "tamanho")
    private String tamanho;

    /**
     * Define a subclasse de {@link Material} a partir do {@code tipo}.
     *
     * @return classe da entidade a ser criada.
     * @throws BusinessException se o tipo for nulo ou inválido.
     */
    public Class<? extends Material> classeEntidade() {
        if (tipo == null) {
            throw new BusinessException("O tipo do material é obrigatório: " + TIPOS + ".");
        }
        return switch (tipo) {
            case "Palheta" -> Palheta.class;
            case "OleoLubrificante" -> OleoLubrificante.class;
            case "Baqueta" -> Baqueta.class;
            case "Pele" -> Pele.class;
            case "Bocal" -> Bocal.class;
            default -> throw new BusinessException("Tipo de material inválido: " + tipo + ". Use " + TIPOS + ".");
        };
    }

    /** Tipos aceitos, usados nas mensagens de erro. */
    private static final String TIPOS = "Palheta, OleoLubrificante, Baqueta, Pele ou Bocal";
}
