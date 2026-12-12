package br.com.ifba.usuario.entity;

/**
 * Perfis de acesso ao sistema. Cada perfil libera um conjunto de rotas
 * (ver {@code SecurityConfig}).
 *
 * @author anriu
 */
public enum Perfil {
    /** Administração da filarmônica: acesso total. */
    ADMIN,
    /** Maestro: gerencia repertório e apresentações; consulta o restante. */
    MAESTRO,
    /** Monitor: acompanha os seus alunos, vê as partes do seu naipe e entrega material ao naipe. */
    MONITOR,
    /** Músico da banda: vê só o que é dele (partes do naipe, apresentações, entregas). */
    MUSICO,
    /** Aluno: vê só o que é dele e as partes liberadas para estudo. */
    ALUNO
}
