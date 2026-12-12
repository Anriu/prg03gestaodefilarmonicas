package br.com.ifba.acessorio.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.pessoa.entity.MusicoBanda;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Registro de entrega de um material avulso a um músico da banda.
 *
 * @author anriu
 */
@Entity
@Table(name = "entregas_material")
@Getter
@Setter
public class EntregaMaterial extends PersistenceEntity {

    /** Músico que recebeu o material. */
    @ManyToOne
    @JoinColumn(name = "musico_id", nullable = false)
    private MusicoBanda musico;

    /** Material entregue. */
    @ManyToOne
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    /** Quantidade entregue (descontada do estoque do material). */
    @Column(name = "quantidade", nullable = false)
    private Integer quantidade;

    /** Dia da entrega (se vier vazio, o Service usa a data de hoje). */
    @Column(name = "data_entrega", nullable = false)
    private LocalDate dataEntrega;
}
