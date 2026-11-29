package br.com.ifba.pessoa.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;


/**
 * Músico que atua como monitor, acompanhando um grupo de alunos.
 * {@code alunos} é carregado de forma LAZY: acesse-o apenas dentro de um Service.
 *
 * @author anriu
 */

@Entity
@Table(name = "tb_monitor")
@Getter
@Setter
public class Monitor extends MusicoBanda {

    // Ignorado no JSON: Monitor -> alunos -> monitor -> alunos... geraria recursão infinita.
    @JsonIgnore
    @OneToMany(mappedBy = "monitor")
    private List<Aluno> alunos = new ArrayList<>();

    private double bolsa;
}