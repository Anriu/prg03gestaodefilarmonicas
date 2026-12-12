package br.com.ifba.material.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Obra do acervo de repertório. Cada obra tem a grade do maestro e as partes
 * instrumentais (uma por voz), que os músicos recebem.
 *
 * @author anriu
 */
@Entity
@Table(name = "partituras")
@Getter
@Setter
@NoArgsConstructor
public class Partitura extends PersistenceEntity {

    /** Nome (título) da obra. */
    @Column(name = "nome", nullable = false)
    private String nome;

    /** Compositor (autor) da obra original. */
    @Column(name = "compositor")
    private String compositor;

    /** Quem fez o arranjo para banda. */
    @Column(name = "arranjador")
    private String arranjador;

    /** Ano de publicação. */
    @Column(name = "ano_publicacao")
    private Integer anoPublicacao;

    /** Estilo musical (ex.: Dobrado, Marcha, Frevo). */
    @Column(name = "estilo")
    private String estilo;

    /** Formato da obra (música única, pot-pourri, medley, fantasia). */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo")
    private TipoMusica tipo;

    /** Nome do arquivo PDF da grade do maestro; {@code null} enquanto não for enviado. */
    @Column(name = "grade_maestro")
    private String gradeMaestro;

    /**
     * Partes instrumentais da obra (lado inverso de {@code ParteInstrumental.partitura}).
     * Ao excluir a partitura, as partes são excluídas junto.
     */
    @OneToMany(mappedBy = "partitura", cascade = CascadeType.REMOVE)
    private List<ParteInstrumental> partes = new ArrayList<>();
}
