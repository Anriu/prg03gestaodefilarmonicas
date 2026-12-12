package br.com.ifba.escola.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Item do plano de uma aula (ex.: "Aquecimento com notas longas", 10 minutos).
 * Não tem tabela própria de entidade: fica na tabela {@code aula_atividades}, presa à aula.
 *
 * @author anriu
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class AtividadeAula {

    /** O que será feito. */
    @Column(name = "descricao", nullable = false)
    private String descricao;

    /** Tempo previsto, em minutos. */
    @Column(name = "minutos")
    private Integer minutos;

    /** Se a atividade já foi feita na aula. */
    @Column(name = "concluida")
    private Boolean concluida = false;
}
