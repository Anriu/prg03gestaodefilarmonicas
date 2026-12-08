package br.com.ifba.instrumento.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Representa a especialização dos instrumentos de sopro.
 * Define características comuns compartilhadas pelas subclasses
 * de madeira e metal.
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_instrumento_sopro")
@Getter
@Setter
public abstract class InstrumentoSopro extends Instrumento {

    /** Afinação do instrumento (Dó, Si Bemol, Mi Bemol ou Fá). */
    @Enumerated(EnumType.STRING)
    private Tonalidade tonalidade;

}