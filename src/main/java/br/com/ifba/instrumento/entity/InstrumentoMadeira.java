package br.com.ifba.instrumento.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Representa os instrumentos pertencentes à família das madeiras.
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_instrumento_madeira")
@Getter
@Setter
public class InstrumentoMadeira extends InstrumentoSopro {

    /** Tipo de palheta (simples, dupla); {@code null} se o instrumento não usa. */
    private String tipoPalheta;

}