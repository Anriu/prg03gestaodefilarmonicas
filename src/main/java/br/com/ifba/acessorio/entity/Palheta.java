package br.com.ifba.acessorio.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Palheta para instrumentos de madeira (clarinete, saxofone, oboé...). Entregue aos músicos.
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_palheta")
@Getter
@Setter
public class Palheta extends Material {

    /** Tipo: simples ou dupla. */
    private String tipoPalheta;

    /** Numeração ou dureza (ex.: 2.5). */
    private String numeracao;

    /** Instrumento para o qual a palheta serve. */
    private String instrumentoIndicado;
}
