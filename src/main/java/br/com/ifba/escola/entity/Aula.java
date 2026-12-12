package br.com.ifba.escola.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.pessoa.entity.Monitor;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Aula da escola de música, dada por um monitor aos alunos que ele acompanha.
 * A turma da aula são os alunos com {@code Aluno.monitor} igual ao monitor da aula.
 *
 * <p>A chamada fica em {@link Presenca}, que aponta para a aula. A aula não tem a lista
 * de presenças mapeada para que a atualização do plano nunca apague a chamada.</p>
 *
 * @author anriu
 */
@Entity
@Table(name = "aulas")
@Getter
@Setter
@NoArgsConstructor
public class Aula extends PersistenceEntity {

    /** Monitor que dá a aula. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "monitor_id", nullable = false)
    private Monitor monitor;

    /** Título curto (ex.: "Aula 14 · Leitura em 2/4"). */
    @Column(name = "titulo", nullable = false)
    private String titulo;

    /** Dia da aula. */
    @Column(name = "data", nullable = false)
    private LocalDate data;

    /** Horário de início. */
    @Column(name = "horario_inicio")
    private LocalTime horarioInicio;

    /** Horário de término. */
    @Column(name = "horario_fim")
    private LocalTime horarioFim;

    /** Objetivo da aula. */
    @Column(name = "objetivo", length = 500)
    private String objetivo;

    /** Partitura, método ou outro material usado. */
    @Column(name = "material_apoio")
    private String materialApoio;

    /** Plano da aula, na ordem em que as atividades acontecem. */
    @ElementCollection
    @CollectionTable(name = "aula_atividades", joinColumns = @JoinColumn(name = "aula_id"))
    @OrderColumn(name = "ordem")
    private List<AtividadeAula> atividades = new ArrayList<>();

    /** Observação geral sobre a turma, escrita depois da aula. */
    @Column(name = "observacao_geral", length = 2000)
    private String observacaoGeral;
}
