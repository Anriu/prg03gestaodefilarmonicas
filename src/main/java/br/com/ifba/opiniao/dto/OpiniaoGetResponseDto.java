package br.com.ifba.opiniao.dto;

import br.com.ifba.material.dto.PartituraResumoResponseDto;
import br.com.ifba.opiniao.entity.SituacaoOpiniao;
import br.com.ifba.opiniao.entity.TipoOpiniao;
import br.com.ifba.pessoa.dto.PessoaResumoResponseDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma opinião. Nas anônimas, {@code autor} vem sempre nulo.
 *
 * @author anriu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OpiniaoGetResponseDto {

    /** ID gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Tipo da opinião. */
    @JsonProperty(value = "tipo")
    private TipoOpiniao tipo;

    /** Texto. */
    @JsonProperty(value = "texto")
    private String texto;

    /** Nota de 1 a 5 (avaliação de repertório). */
    @JsonProperty(value = "nota")
    private Integer nota;

    /** Música avaliada (resumo). */
    @JsonProperty(value = "partitura")
    private PartituraResumoResponseDto partitura;

    /** Se foi enviada como anônima. */
    @JsonProperty(value = "anonima")
    private Boolean anonima;

    /** Aluno que escreveu (resumo); nulo nas anônimas. */
    @JsonProperty(value = "autor")
    private PessoaResumoResponseDto autor;

    /** Naipe do aluno. */
    @JsonProperty(value = "naipe")
    private String naipe;

    /** Nova, lida ou respondida. */
    @JsonProperty(value = "situacao")
    private SituacaoOpiniao situacao;

    /** Resposta da equipe. */
    @JsonProperty(value = "resposta")
    private String resposta;

    /** Quando foi enviada. */
    @JsonProperty(value = "dataEnvio")
    private LocalDateTime dataEnvio;

    /** Quando foi respondida. */
    @JsonProperty(value = "dataResposta")
    private LocalDateTime dataResposta;
}
