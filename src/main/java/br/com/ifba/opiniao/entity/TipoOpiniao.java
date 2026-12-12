package br.com.ifba.opiniao.entity;

/**
 * Tipo da opinião enviada por um aluno.
 *
 * @author anriu
 */
public enum TipoOpiniao {
    /** Ideia de melhoria para a banda ou para a escola. */
    SUGESTAO,
    /** Algo que não está bom. */
    RECLAMACAO,
    /** Algo que está bom. */
    ELOGIO,
    /** Nota de 1 a 5 para uma música do repertório. */
    AVALIACAO_REPERTORIO
}
