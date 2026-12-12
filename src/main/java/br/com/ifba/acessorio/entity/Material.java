package br.com.ifba.acessorio.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Material avulso comprado à parte dos instrumentos (palhetas, óleos, baquetas, peles e bocais).
 *
 * <p>Usa a estratégia JOINED, como {@code Instrumento} e {@code Pessoa}: os atributos comuns
 * ficam em {@code tb_material} e cada tipo tem a sua tabela.</p>
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_material")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
public abstract class Material extends PersistenceEntity {

    /** Tipo informado no cadastro: "Palheta", "OleoLubrificante", "Baqueta", "Pele" ou "Bocal". */
    private String tipo;

    /** Marca. */
    private String marca;

    /** Modelo. */
    private String modelo;

    /** Quantidade disponível no estoque. Diminui a cada entrega a um músico. */
    private Integer quantidadeEstoque;

    /**
     * Representação legível do material (ex.: logs e listagens).
     *
     * @return tipo, marca e modelo.
     */
    @Override
    public String toString() {
        return tipo + " " + (marca == null ? "" : marca) + " " + (modelo == null ? "" : modelo);
    }
}
