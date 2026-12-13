package br.com.ifba.pessoa.dto;

import br.com.ifba.instrumento.dto.InstrumentoResumoResponseDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma pessoa.
 * Campos que não pertencem ao tipo da pessoa são omitidos do JSON.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PessoaGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Tipo da pessoa: "Aluno", "Musico", "Monitor" ou "Maestro". */
    @JsonProperty(value = "tipo")
    private String tipo;

    /** Nome completo. */
    @JsonProperty(value = "nome")
    private String nome;

    /** CPF. */
    @JsonProperty(value = "cpf")
    private String cpf;

    /** Data de nascimento (texto, ex.: 21/05/2010). */
    @JsonProperty(value = "dataNascimento")
    private String dataNascimento;

    /** Matrícula na escola de música. */
    @JsonProperty(value = "matricula")
    private String matricula;

    /** Ano em que a pessoa entrou na banda. */
    @JsonProperty(value = "anoEntrada")
    private Integer anoEntrada;

    /** Instrumento usado (resumo). */
    @JsonProperty(value = "instrumento")
    private InstrumentoResumoResponseDto instrumento;

    /** Monitor responsável (resumo). */
    @JsonProperty(value = "monitor")
    private PessoaResumoResponseDto monitor;

    /** Naipe (músico e monitor). */
    @JsonProperty(value = "naipe")
    private String naipe;

    /** Valor da bolsa (monitor). */
    @JsonProperty(value = "bolsa")
    private Double bolsa;

    /** Contrato (maestro). */
    @JsonProperty(value = "contrato")
    private String contrato;

    /** Salário (maestro). */
    @JsonProperty(value = "salario")
    private Double salario;
}
