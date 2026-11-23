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
public class Maestro extends Aluno{
    
    private String contrato;
    private double salario;
    
}
