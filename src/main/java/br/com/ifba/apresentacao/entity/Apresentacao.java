package br.com.ifba.apresentacao.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.material.entity.Partitura;
import br.com.ifba.pessoa.entity.MusicoBanda;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Apresentação da filarmônica, com os músicos escalados e as músicas tocadas.
 *
 * @author anriu
 */
@Entity
@Table(name = "apresentacoes")
@Getter
@Setter
@NoArgsConstructor
public class Apresentacao extends PersistenceEntity {

    /** Data da apresentação. */
    @Column(name = "data", nullable = false)
    private LocalDate data;

    /** Horário de início. */
    @Column(name = "horario")
    private LocalTime horario;

    /** Local da apresentação. */
    @Column(name = "local_apresentacao", nullable = false)
    private String local;

    /** Descrição livre (evento, contratante, observações). */
    @Column(name = "descricao", length = 1000)
    private String descricao;

    /** Músicos escalados (tabela de ligação {@code apresentacao_musicos}). */
    @ManyToMany
    @JoinTable(
        name = "apresentacao_musicos",
        joinColumns = @JoinColumn(name = "apresentacao_id"),
        inverseJoinColumns = @JoinColumn(name = "musico_id")
    )
    private List<MusicoBanda> musicos = new ArrayList<>();

    /**
     * Músicas tocadas, na ordem de execução (tabela {@code apresentacao_repertorio}).
     * A coluna {@code ordem} guarda a posição de cada obra no programa.
     */
    @ManyToMany
    @JoinTable(
        name = "apresentacao_repertorio",
        joinColumns = @JoinColumn(name = "apresentacao_id"),
        inverseJoinColumns = @JoinColumn(name = "partitura_id")
    )
    @OrderColumn(name = "ordem")
    private List<Partitura> repertorio = new ArrayList<>();
}
