package br.com.ifba.pessoa.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Maestro (regente) da filarmônica.
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_maestro")
@Getter
@Setter
public class Maestro extends Aluno {

    /** Tipo ou número do contrato do maestro. */
    private String contrato;
    /** Salário do maestro. */
    private double salario;

}
