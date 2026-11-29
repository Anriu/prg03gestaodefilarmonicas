package br.com.ifba.pessoa.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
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
// Pessoa é abstrata: o campo "tipo" do JSON diz qual subclasse o Jackson deve criar
// (mesmo padrão usado em Instrumento).
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "tipo",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Aluno.class, name = "Aluno"),
        @JsonSubTypes.Type(value = MusicoBanda.class, name = "Musico"),
        @JsonSubTypes.Type(value = Monitor.class, name = "Monitor"),
        @JsonSubTypes.Type(value = Maestro.class, name = "Maestro")
})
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
