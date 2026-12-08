package br.com.ifba.material.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Estante de partitura do patrimônio da filarmônica.
 *
 * @author anriu
 */
@Entity
@Table(name = "estantes")
@Getter
@Setter
@NoArgsConstructor
public class Estante extends PersistenceEntity {

    /** Modelo da estante (ex.: dobrável, fixa). */
    @Column(name = "modelo", nullable = false)
    private String modelo;

    /** Observações livres (estado de conservação, local etc.). */
    @Column(name = "observacoes")
    private String observacoes;
}