package br.com.ifba.opiniao.entity;

/**
 * Andamento da opinião dentro da equipe.
 *
 * @author anriu
 */
public enum SituacaoOpiniao {
    /** Ainda ninguém leu. */
    NOVA,
    /** Alguém da equipe já leu. */
    LIDA,
    /** A equipe respondeu. */
    RESPONDIDA
}
