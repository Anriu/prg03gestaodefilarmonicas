package br.com.ifba.acessorio.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de um material.
 * Campos que não pertencem ao tipo do material são omitidos do JSON.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MaterialGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Tipo do material: "Palheta", "OleoLubrificante", "Baqueta", "Pele" ou "Bocal". */
    @JsonProperty(value = "tipo")
    private String tipo;

    /** Marca. */
    @JsonProperty(value = "marca")
    private String marca;

    /** Modelo. */
    @JsonProperty(value = "modelo")
    private String modelo;

    /** Quantidade em estoque. Se não for enviada, fica 0. */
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
}
