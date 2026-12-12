package br.com.ifba.teoria.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Lição da trilha de teoria musical. As lições publicadas ficam abertas ao público;
 * os exercícios valem nota só para alunos logados.
 *
 * @author anriu
 */
@Entity
@Table(name = "licoes")
@Getter
@Setter
@NoArgsConstructor
public class Licao extends PersistenceEntity {

    /** Posição na trilha (1, 2, 3...). Não se repete. */
    @Column(name = "ordem", nullable = false, unique = true)
    private Integer ordem;

    /** Título da lição. */
    @Column(name = "titulo", nullable = false)
    private String titulo;

    /** Nível de dificuldade. */
    @Enumerated(EnumType.STRING)
    @Column(name = "nivel", nullable = false)
    private NivelLicao nivel;

    /** Tempo estimado de leitura, em minutos. */
    @Column(name = "minutos_leitura")
    private Integer minutosLeitura;

    /** Texto da lição. */
    @Column(name = "conteudo", nullable = false, length = 10000)
    private String conteudo;

    /** Se já aparece na trilha pública. */
    @Column(name = "publicada", nullable = false)
    private Boolean publicada = false;
}
