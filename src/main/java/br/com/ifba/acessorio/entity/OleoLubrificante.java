package br.com.ifba.acessorio.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Óleo de lubrificação para os metais. Entregue aos músicos.
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_oleo_lubrificante")
@Getter
@Setter
public class OleoLubrificante extends Material {

    /** Uso: pistão, rotor ou vara. */
    private String tipoOleo;

    /** Volume do frasco em ml. */
    private Integer volumeMl;
}
