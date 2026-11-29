package br.com.ifba.pessoa.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Classe base das pessoas da filarmônica (alunos, músicos, monitores e maestros).
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_pessoa")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
public abstract class Pessoa extends PersistenceEntity {

    private String nome;
    private String cpf;

    /**
     * Nome do atributo corrigido (antes "dataNascinmento"); a coluna antiga é
     * mantida para não perder os dados já gravados.
     */
    @Column(name = "data_nascinmento")
    private String dataNascimento;

    private String tipo;

    @Override
    public String toString() {
        return nome;
    }

}
