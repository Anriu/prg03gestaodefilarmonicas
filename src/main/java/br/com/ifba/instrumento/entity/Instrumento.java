package br.com.ifba.instrumento.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Classe base responsável por representar um instrumento musical.
 * Centraliza os atributos comuns compartilhados por todas as
 * especializações do sistema.
 *
 * <p>Utiliza a estratégia JOINED: os atributos comuns ficam em
 * {@code tb_instrumento} e cada especialização tem sua própria tabela.</p>
 *
 * <p>O aluno que usa o instrumento é registrado apenas em {@code Aluno.instrumento}.</p>
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_instrumento")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
public abstract class Instrumento extends PersistenceEntity {

    /** Nome do instrumento (ex.: Clarinete). */
    private String nome;
    /** Família informada no cadastro: "Madeira", "Metal" ou "Percussão". */
    private String tipo;
    /** Número de série do fabricante. */
    private String numSerie;
    /** Marca do instrumento. */
    private String marca;
    /** Modelo do instrumento. */
    private String modelo;
    /** Estado de conservação (ex.: "Funcionando", "Quebrado"). */
    private String estadoConservacao;

    /**
     * Representação legível do instrumento (ex.: logs e listagens).
     */
    @Override
    public String toString() {
        return tipo == null ? nome : nome + " (" + tipo + ")";
    }

}