package br.com.ifba.material.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.instrumento.entity.Instrumento;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Partitura do acervo, associada aos instrumentos para os quais foi arranjada.
 *
 * @author anriu
 */
@Entity
@Table(name = "partituras")
@Getter
@Setter
@NoArgsConstructor
public class Partitura extends PersistenceEntity {

    /** Nome da música. */
    @Column(name = "nome", nullable = false)
    private String nome;

    /** Quem fez o arranjo para banda. */
    @Column(name = "arranjador")
    private String arranjador;

    /** Compositor da música original. */
    @Column(name = "compositor")
    private String compositor;

    /** Estilo musical (ex.: Dobrado, Marcha, Frevo). */
    @Column(name = "estilo")
    private String estilo;

    /** Tipo de peça musical (ex.: sacra, popular, de concerto). */
    @Column(name = "tipo_musical")
    private String tipoMusical;

    /** Instrumentos para os quais a partitura foi arranjada (tabela {@code partitura_instrumentos}). */
    @ManyToMany
    @JoinTable(
        name = "partitura_instrumentos",
        joinColumns = @JoinColumn(name = "partitura_id"),
        inverseJoinColumns = @JoinColumn(name = "instrumento_id")
    )
    private List<Instrumento> instrumentos;
}