package br.com.ifba.material.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Parte de uma obra para uma voz (ex.: "Clarinete 1"), com o PDF que o músico recebe.
 *
 * <p>Quando o acervo tem a obra inteira num único PDF, a parte guarda a página
 * inicial e a final dentro desse arquivo.</p>
 *
 * @author anriu
 */
@Entity
@Table(name = "partes_instrumentais")
@Getter
@Setter
@NoArgsConstructor
public class ParteInstrumental extends PersistenceEntity {

    /** Obra a que a parte pertence. */
    @ManyToOne
    @JoinColumn(name = "partitura_id", nullable = false)
    private Partitura partitura;

    /** Voz da parte (ex.: "Clarinete 1", "Trompete 2", "Bombo"). */
    @Column(name = "voz", nullable = false)
    private String voz;

    /** Naipe que recebe a parte (ex.: Clarinetes, Trompetes, Percussão). */
    @Column(name = "naipe")
    private String naipe;

    /** Nome do arquivo PDF da parte; {@code null} enquanto não for enviado. */
    @Column(name = "arquivo")
    private String arquivo;

    /** Página inicial dentro do PDF, quando o arquivo tem a obra inteira. */
    @Column(name = "pagina_inicial")
    private Integer paginaInicial;

    /** Página final dentro do PDF, quando o arquivo tem a obra inteira. */
    @Column(name = "pagina_final")
    private Integer paginaFinal;

    /**
     * Se os alunos podem abrir esta parte para estudar. Quem libera é o monitor, o maestro ou a administração.
     * A coluna aceita nulo para não falhar nas partes que já existiam; nulo conta como não liberada.
     */
    @Column(name = "liberada_para_alunos")
    private Boolean liberadaParaAlunos = false;
}
