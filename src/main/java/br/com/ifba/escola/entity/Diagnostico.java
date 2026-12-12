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
 * Avaliação periódica do aluno. Cada critério recebe uma nota de 1 a 5.
 * O mais recente aparece na ficha do aluno, e os anteriores mostram a evolução.
 *
 * @author anriu
 */
@Entity
@Table(name = "diagnosticos")
@Getter
@Setter
@NoArgsConstructor
public class Diagnostico extends PersistenceEntity {

    /** Aluno avaliado. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    /** Usuário que avaliou; preenchido pelo Service com o usuário logado. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "avaliador_id", nullable = false)
    private Usuario avaliador;

    /** Dia da avaliação. */
    @Column(name = "data", nullable = false)
    private LocalDate data;

    /** Leitura de partitura (1 a 5). */
    @Column(name = "leitura", nullable = false)
    private Integer leitura;

    /** Ritmo (1 a 5). */
    @Column(name = "ritmo", nullable = false)
    private Integer ritmo;

    /** Afinação (1 a 5). */
    @Column(name = "afinacao", nullable = false)
    private Integer afinacao;

    /** Sonoridade (1 a 5). */
    @Column(name = "sonoridade", nullable = false)
    private Integer sonoridade;

    /** Postura e respiração (1 a 5). */
    @Column(name = "postura", nullable = false)
    private Integer postura;

    /** Disciplina e frequência (1 a 5). */
    @Column(name = "disciplina", nullable = false)
    private Integer disciplina;

    /** O que o aluno deve trabalhar em seguida. */
    @Column(name = "proximos_passos", length = 1000)
    private String proximosPassos;

    /** Se o avaliador considera o aluno pronto para tocar com a banda. */
    @Column(name = "pronto_para_banda", nullable = false)
    private Boolean prontoParaBanda = false;
}
