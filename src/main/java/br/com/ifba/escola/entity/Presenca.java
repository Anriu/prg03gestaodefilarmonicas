package br.com.ifba.escola.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.pessoa.entity.Aluno;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Registro da chamada: a situação de um aluno em uma aula.
 * Cada aluno aparece no máximo uma vez por aula.
 *
 * @author anriu
 */
@Entity
@Table(name = "presencas",
        uniqueConstraints = @UniqueConstraint(columnNames = {"aula_id", "aluno_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Presenca extends PersistenceEntity {

    /** Aula da chamada. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "aula_id", nullable = false)
    private Aula aula;

    /** Aluno chamado. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    /** Presente, falta ou falta justificada. */
    @Enumerated(EnumType.STRING)
    @Column(name = "situacao", nullable = false)
    private SituacaoPresenca situacao;

    /** Motivo da falta justificada, ou outra anotação curta. */
    @Column(name = "justificativa")
    private String justificativa;
}
