package br.com.ifba.opiniao.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.material.entity.Partitura;
import br.com.ifba.pessoa.entity.Aluno;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Opinião de um aluno: sugestão, reclamação, elogio ou avaliação de uma música do repertório.
 *
 * <p>Quando o aluno escolhe enviar como anônimo, o autor <strong>não é gravado</strong>:
 * nem a administração consegue descobrir quem escreveu. Fica só o naipe, para que o
 * monitor do naipe possa ler.</p>
 *
 * @author anriu
 */
@Entity
@Table(name = "opinioes")
@Getter
@Setter
@NoArgsConstructor
public class Opiniao extends PersistenceEntity {

    /** Sugestão, reclamação, elogio ou avaliação de repertório. */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoOpiniao tipo;

    /** Texto da opinião. */
    @Column(name = "texto", nullable = false, length = 1000)
    private String texto;

    /** Nota de 1 a 5; obrigatória na avaliação de repertório. */
    @Column(name = "nota")
    private Integer nota;

    /** Música avaliada; obrigatória na avaliação de repertório. */
    @ManyToOne
    @JoinColumn(name = "partitura_id")
    private Partitura partitura;

    /** Se foi enviada como anônima. */
    @Column(name = "anonima", nullable = false)
    private Boolean anonima = false;

    /** Aluno que escreveu; sempre {@code null} quando a opinião é anônima. */
    @ManyToOne
    @JoinColumn(name = "autor_id")
    private Aluno autor;

    /** Naipe do aluno no momento do envio, usado para o monitor do naipe ler. */
    @Column(name = "naipe")
    private String naipe;

    /** Nova, lida ou respondida. */
    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false)
    private SituacaoOpiniao situacao = SituacaoOpiniao.NOVA;

    /** Resposta da equipe. */
    @Column(name = "resposta", length = 1000)
    private String resposta;

    /** Quando foi enviada. */
    @Column(name = "data_envio", nullable = false)
    private LocalDateTime dataEnvio;

    /** Quando foi respondida. */
    @Column(name = "data_resposta")
    private LocalDateTime dataResposta;
}
