package br.com.ifba.acessorio.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Bocal para os metais. Compra rara.
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_bocal")
@Getter
@Setter
public class Bocal extends Material {

    /** Tamanho (ex.: 7C). */
    private String tamanho;

    /** Instrumento para o qual o bocal serve. */
    private String instrumentoIndicado;
}
