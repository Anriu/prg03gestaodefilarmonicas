package br.com.ifba.instrumento.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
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
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "tipo",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = InstrumentoMadeira.class, name = "Madeira"),
        @JsonSubTypes.Type(value = InstrumentoMetal.class, name = "Metal"),
        @JsonSubTypes.Type(value = InstrumentoPercussao.class, name = "Percussão")
})
public abstract class Instrumento extends PersistenceEntity {

    private String nome;
    private String tipo;
    private String numSerie;
    private String marca;
    private String modelo;
    private String estadoConservacao;

    /**
     * Representação legível do instrumento (ex.: logs e listagens).
     */
    @Override
    public String toString() {
        return tipo == null ? nome : nome + " (" + tipo + ")";
    }

}