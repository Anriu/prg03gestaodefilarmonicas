package br.com.ifba.acessorio.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Baqueta para a percussão. Entregue aos músicos.
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_baqueta")
@Getter
@Setter
public class Baqueta extends Material {

    /** Tipo (ex.: caixa, bumbo, prato). */
    private String tipoBaqueta;
}
