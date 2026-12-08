package br.com.ifba.fardamento.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.pessoa.entity.MusicoBanda;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

/**
 * Registro de entrega de peças de fardamento a um músico da banda.
 *
 * @author anriu
 */
@Entity
@Table(name = "entregas_farda")
@Getter
@Setter
public class EntregaFarda extends PersistenceEntity {

    /** Músico da banda que recebeu as peças. */
    @ManyToOne
    @JoinColumn(name = "musico_id", nullable = false)
    private MusicoBanda musico;

    /** Dia em que as peças foram entregues (se vier vazio, o Service usa a data de hoje). */
    @Column(name = "data_entrega", nullable = false)
    private LocalDate dataEntrega;

    /** Data combinada para a devolução; opcional. */
    @Column(name = "data_devolucao_prevista")
    private LocalDate dataDevolucaoPrevista;

    /** Peças entregues ao músico (tabela de ligação {@code entrega_pecas}). */
    @ManyToMany
    @JoinTable(
        name = "entrega_pecas",
        joinColumns = @JoinColumn(name = "entrega_id"),
        inverseJoinColumns = @JoinColumn(name = "peca_id")
    )
    private List<PecaFardamento> pecasEntregues;
}