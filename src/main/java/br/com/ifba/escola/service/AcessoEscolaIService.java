package br.com.ifba.escola.service;

import br.com.ifba.escola.entity.Aula;
import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.pessoa.entity.Monitor;
import br.com.ifba.usuario.entity.Usuario;

/**
 * Regras de quem pode ver e alterar os dados da escola.
 *
 * <p>A administração e o maestro acessam todos os alunos e aulas. O monitor só acessa os
 * alunos que acompanha ({@code Aluno.monitor}) e as próprias aulas. Essas regras ficam aqui
 * para que aulas, chamada, observações, diagnósticos e progresso na teoria usem a mesma conferência.</p>
 *
 * @author anriu
 */
public interface AcessoEscolaIService {

    /**
     * @return o usuário logado.
     */
    Usuario usuarioLogado();

    /**
     * @return o monitor ligado ao usuário logado.
     * @throws br.com.ifba.infrastructure.exception.ForbiddenException se o usuário logado não for monitor.
     */
    Monitor monitorLogado();

    /**
     * Busca um aluno pelo ID (monitores e músicos também são alunos, por herança).
     *
     * @param alunoId ID da pessoa.
     * @return o aluno.
     * @throws br.com.ifba.infrastructure.exception.NotFoundException se a pessoa não existir.
     * @throws br.com.ifba.infrastructure.exception.BusinessException se a pessoa não for aluno.
     */
    Aluno buscarAluno(Long alunoId);

    /**
     * Confere se o usuário logado pode acessar os dados do aluno.
     *
     * @param aluno aluno consultado.
     * @throws br.com.ifba.infrastructure.exception.ForbiddenException se não puder.
     */
    void conferirAcessoAoAluno(Aluno aluno);

    /**
     * Confere se o usuário logado pode acessar a aula.
     *
     * @param aula aula consultada.
     * @throws br.com.ifba.infrastructure.exception.ForbiddenException se não puder.
     */
    void conferirAcessoAAula(Aula aula);
}
