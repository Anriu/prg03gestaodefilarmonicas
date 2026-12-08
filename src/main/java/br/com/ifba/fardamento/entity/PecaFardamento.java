package br.com.ifba.fardamento.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Peça individual de fardamento mantida em estoque (blusa, calça, quepe...).
 *
 * @author anriu
 */
@Entity
@Table(name = "pecas_fardamento")
@Getter
@Setter
@NoArgsConstructor
public class PecaFardamento extends PersistenceEntity {

    /** Tipo da peça (blusa, calça, quepe...). */
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_peca", nullable = false)
    private TipoPecaFardamento tipoPeca;

    /** Tamanho da peça (ex.: P, M, G, 40). */
    @Column(name = "tamanho", nullable = false)
    private String tamanho;

    /** Quantidade dessa peça disponível no estoque. */
    @Column(name = "quantidade_estoque")
    private Integer quantidadeEstoque;

    /** Situação da peça (disponível, ocupada, em manutenção...). */
    @Enumerated(EnumType.STRING)
    @Column(name = "status_farda")
    private StatusFarda statusFarda;

    /** Observações livres sobre a peça. */
    @Column(name = "observacoes")
    private String observacoes;
}