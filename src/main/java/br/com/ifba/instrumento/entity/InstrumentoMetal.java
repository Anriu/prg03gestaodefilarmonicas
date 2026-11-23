package br.com.ifba.instrumento.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Representa os instrumentos pertencentes à família dos metais.
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_instrumento_metal")
@Getter
@Setter
public class InstrumentoMetal extends InstrumentoSopro {

    private Integer qtdPistoes;

    private boolean possuiRotor;

}