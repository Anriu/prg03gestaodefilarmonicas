package br.com.ifba.pessoa.entity;

import br.com.ifba.instrumento.entity.Instrumento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Aluno da escola de música. Um instrumento só pode estar
 * alocado a um aluno por vez (ver {@code InstrumentoRepository.listarDisponiveis}).
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_aluno")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
public class Aluno extends Pessoa {

    /**
     * Matrícula gerada pelo sistema no formato ano + F25 + sequência (ex.: 2026F25001).
     * Não muda depois de gerada.
     */
    private String matricula;

    /** Ano em que a pessoa entrou na banda; usado para montar a matrícula. */
    @Column(name = "ano_entrada")
    private Integer anoEntrada;

    /** Instrumento que está com o aluno; {@code null} se nenhum. */
    @ManyToOne
    @JoinColumn(name = "instrumento_id")
    private Instrumento instrumento;

    /**
     * Monitor que acompanha o aluno; {@code null} se nenhum.
     * Carregado junto com o aluno (EAGER, padrão do {@code @ManyToOne}): o ObjectMapperUtil
     * copia os campos diretamente e não conseguiria ler um proxy LAZY ao montar o DTO.
     */
    @ManyToOne
    @JoinColumn(name = "monitor_id")
    private Monitor monitor;
}