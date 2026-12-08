package br.com.ifba.pessoa.entity;

import br.com.ifba.fardamento.entity.Farda;
import br.com.ifba.instrumento.entity.Instrumento;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Músico que já integra a banda (evolução do aluno).
 *
 * @author anriu
 */
@Entity
@Table(name = "tb_musico_banda")
@Getter
@Setter
public class MusicoBanda extends Aluno {


    /** Naipe em que o músico toca (ex.: clarinetes, trompetes). */
    private String naipe;

    /** Farda atribuída ao músico. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farda_id")
    private Farda farda;

    // Próximos atributos previstos: Estante e Partituras do músico.
}
