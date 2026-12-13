package br.com.ifba.pessoa.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.pessoa.entity.Maestro;
import br.com.ifba.pessoa.entity.Monitor;
import br.com.ifba.pessoa.entity.MusicoBanda;
import br.com.ifba.pessoa.entity.Pessoa;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar uma pessoa (POST).
 * Um único DTO atende a todos os tipos: o campo {@code tipo} define a subclasse
 * e os campos que não pertencem a ela são ignorados. Instrumento e monitor chegam
 * apenas pelos IDs e são resolvidos no Service.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PessoaPostRequestDto {

    /** Tipo da pessoa: "Aluno", "Musico", "Monitor" ou "Maestro". */
    @NotBlank(message = "O tipo da pessoa é obrigatório: Aluno, Musico, Monitor ou Maestro.")
    @JsonProperty(value = "tipo")
    private String tipo;

    /** Nome completo. */
    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
    @JsonProperty(value = "nome")
    private String nome;

    /** CPF. */
    @Pattern(regexp = "\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}", message = "O CPF deve ter 11 dígitos (com ou sem pontuação).")
    @JsonProperty(value = "cpf")
    private String cpf;

    /** Data de nascimento (texto, ex.: 21/05/2010). */
    @JsonProperty(value = "dataNascimento")
    private String dataNascimento;

    /**
     * Ano em que a pessoa entrou na banda. Opcional: sem ele, vale o ano atual.
     * A matrícula não vem no corpo: o sistema gera a partir deste ano.
     */
    @Min(value = 1900, message = "O ano de entrada deve ser a partir de 1900.")
    @JsonProperty(value = "anoEntrada")
    private Integer anoEntrada;

    /** ID do instrumento usado pelo aluno. */
    @JsonProperty(value = "instrumentoId")
    private Long instrumentoId;

    /** ID do monitor responsável. */
    @JsonProperty(value = "monitorId")
    private Long monitorId;

    /** Naipe (músico e monitor). */
    @JsonProperty(value = "naipe")
    private String naipe;

    /** Valor da bolsa (monitor). */
    @PositiveOrZero(message = "A bolsa não pode ser negativa.")
    @JsonProperty(value = "bolsa")
    private Double bolsa;

    /** Contrato (maestro). */
    @JsonProperty(value = "contrato")
    private String contrato;

    /** Salário (maestro). */
    @PositiveOrZero(message = "O salário não pode ser negativo.")
    @JsonProperty(value = "salario")
    private Double salario;

    /**
     * Define qual subclasse de {@link Pessoa} será criada a partir do campo {@code tipo}.
     * Necessário porque o ObjectMapperUtil não consegue instanciar a classe abstrata {@link Pessoa}.
     *
     * @return subclasse correspondente ao tipo informado.
     * @throws BusinessException se o tipo não for informado ou for inválido.
     */
    public Class<? extends Pessoa> classeEntidade() {
        if (tipo == null) {
            throw new BusinessException("O tipo da pessoa é obrigatório: Aluno, Musico, Monitor ou Maestro.");
        }
        return switch (tipo) {
            case "Aluno" -> Aluno.class;
            case "Musico" -> MusicoBanda.class;
            case "Monitor" -> Monitor.class;
            case "Maestro" -> Maestro.class;
            default -> throw new BusinessException(
                    "Tipo de pessoa inválido: " + tipo + ". Use Aluno, Musico, Monitor ou Maestro.");
        };
    }
}
