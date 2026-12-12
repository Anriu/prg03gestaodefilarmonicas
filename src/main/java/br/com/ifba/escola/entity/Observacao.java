package br.com.ifba.escola.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.usuario.entity.Usuario;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Anotação sobre um aluno, feita pelo monitor, pelo maestro ou pela administração.
 * Forma o histórico que aparece na ficha do aluno.
 *
 * @author anriu
 */
@Entity
@Table(name = "observacoes_aluno")
@Getter
@Setter
@NoArgsConstructor
public class Observacao extends PersistenceEntity {

    /** Aluno observado. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    /** Usuário que escreveu; preenchido pelo Service com o usuário logado. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    /** Dia a que a observação se refere. */
    @Column(name = "data", nullable = false)
    private LocalDate data;

    /** Assunto. */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoObservacao tipo;

    /** Texto da observação. */
    @Column(name = "texto", nullable = false, length = 1000)
    private String texto;
}
