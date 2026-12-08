package br.com.ifba.fardamento.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Conjunto completo de fardamento montado a partir de peças individuais.
 *
 * @author anriu
 */
@Entity
@Table(name = "fardas")
@Getter
@Setter
public class Farda extends PersistenceEntity {

    /** Nome do conjunto (ex.: "Farda de gala"). */
    @Column(name = "nome_conjunto", nullable = false)
    private String nome;

    /** Modelo da farda: masculina ou feminina. */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_farda")
    private TipoFarda tipoFarda;


    /** Peças que compõem o conjunto (tabela de ligação {@code farda_pecas}). */
    @ManyToMany
    @JoinTable(
        name = "farda_pecas",
        joinColumns = @JoinColumn(name = "farda_id"),
        inverseJoinColumns = @JoinColumn(name = "peca_fardamento_id")
    )
    private List<PecaFardamento> pecas;
}