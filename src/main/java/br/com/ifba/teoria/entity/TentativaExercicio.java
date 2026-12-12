package br.com.ifba.teoria.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.pessoa.entity.Aluno;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Resultado de uma vez em que o aluno respondeu o exercício de uma lição.
 * O aluno pode refazer; a melhor nota conta no progresso.
 *
 * @author anriu
 */
@Entity
@Table(name = "tentativas_exercicio")
@Getter
@Setter
@NoArgsConstructor
public class TentativaExercicio extends PersistenceEntity {

    /** Aluno que respondeu. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    /** Lição do exercício. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "licao_id", nullable = false)
    private Licao licao;

    /** Quando respondeu. */
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    /** Quantas questões acertou. */
    @Column(name = "acertos", nullable = false)
    private Integer acertos;

    /** Quantas questões o exercício tinha. */
    @Column(name = "total_questoes", nullable = false)
    private Integer totalQuestoes;

    /** Nota de 0 a 10, com uma casa decimal. */
    @Column(name = "nota", nullable = false)
    private Double nota;
}
