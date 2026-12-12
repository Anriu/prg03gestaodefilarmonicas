package br.com.ifba.escola.entity;

/**
 * Situação do aluno na chamada de uma aula.
 *
 * @author anriu
 */
public enum SituacaoPresenca {
    /** Compareceu à aula. */
    PRESENTE,
    /** Faltou sem justificativa. */
    FALTA,
    /** Faltou com justificativa (atestado, viagem, aviso prévio). */
    JUSTIFICADA
}
