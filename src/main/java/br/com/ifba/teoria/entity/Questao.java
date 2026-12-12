package br.com.ifba.teoria.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Questão de múltipla escolha do exercício de uma lição.
 * O gabarito ({@code respostaCorreta}) nunca é enviado nas rotas públicas.
 *
 * @author anriu
 */
@Entity
@Table(name = "questoes")
@Getter
@Setter
@NoArgsConstructor
public class Questao extends PersistenceEntity {

    /** Lição a que a questão pertence. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "licao_id", nullable = false)
    private Licao licao;

    /** Posição da questão no exercício. */
    @Column(name = "ordem")
    private Integer ordem;

    /** Pergunta. */
    @Column(name = "enunciado", nullable = false, length = 500)
    private String enunciado;

    /** Alternativas, na ordem em que aparecem (tabela {@code questao_alternativas}). */
    @ElementCollection
    @CollectionTable(name = "questao_alternativas", joinColumns = @JoinColumn(name = "questao_id"))
    @OrderColumn(name = "posicao")
    @Column(name = "texto", nullable = false)
    private List<String> alternativas = new ArrayList<>();

    /** Posição (começando em 0) da alternativa certa. */
    @Column(name = "resposta_correta", nullable = false)
    private Integer respostaCorreta;

    /** Explicação mostrada depois da correção. */
    @Column(name = "explicacao", length = 500)
    private String explicacao;
}
