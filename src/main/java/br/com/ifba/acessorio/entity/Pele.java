package br.com.ifba.acessorio.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Pele de instrumento de percussão. Usada só na manutenção, em ocasiões raras.
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_pele")
@Getter
@Setter
public class Pele extends Material {

    /** Tipo (ex.: animal, sintética). */
    private String tipoPele;

    /** Diâmetro (ex.: 14"). */
    private String diametro;
}
