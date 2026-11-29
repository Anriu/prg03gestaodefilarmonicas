package br.com.ifba.pessoa.entity;

import br.com.ifba.instrumento.entity.Instrumento;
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

    private String matricula;
    
    @ManyToOne
    @JoinColumn(name = "instrumento_id")
    private Instrumento instrumento;

    // Carregado junto com o aluno (EAGER): o ObjectMapperUtil copia os campos diretamente
    // e não conseguiria ler um proxy LAZY ao montar o DTO de resposta.
    @ManyToOne
    @JoinColumn(name = "monitor_id")
    private Monitor monitor;
}