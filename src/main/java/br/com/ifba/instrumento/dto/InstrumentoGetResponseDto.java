package br.com.ifba.instrumento.dto;

import br.com.ifba.instrumento.entity.Tonalidade;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de um instrumento.
 * Campos que não pertencem à família do instrumento são omitidos do JSON.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InstrumentoGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Família do instrumento: "Madeira", "Metal" ou "Percussão". */
    @JsonProperty(value = "tipo")
    private String tipo;

    /** Nome do instrumento. */
    @JsonProperty(value = "nome")
    private String nome;

    /** Número de série. */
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
    @JsonProperty(value = "qtdPistoes")
    private Integer qtdPistoes;

    /** Se possui rotor (metal). */
    @JsonProperty(value = "possuiRotor")
    private Boolean possuiRotor;

    /** Tipo de pele (percussão). */
    @JsonProperty(value = "tipoPele")
    private String tipoPele;

    /** Tipo de baqueta (percussão). */
    @JsonProperty(value = "tipoBaqueta")
    private String tipoBaqueta;
}
