package br.com.ifba.escola.service;

import br.com.ifba.escola.entity.Diagnostico;
import br.com.ifba.infrastructure.service.GenericService;
import java.util.List;

/**
 * Interface de contrato para as regras de negócio de Diagnostico.
 *
 * @author anriu
 */
public interface DiagnosticoIService extends GenericService<Diagnostico> {

    /**
     * Lista os diagnósticos do aluno, conferindo se o usuário logado pode vê-los.
     *
     * @param alunoId ID do aluno.
     * @return diagnósticos do aluno, dos mais recentes para os mais antigos.
     */
    List<Diagnostico> findByAluno(Long alunoId);

    /**
     * @return diagnósticos que indicam o aluno como pronto para a banda, do mais recente para o mais antigo.
     */
    List<Diagnostico> listarProntosParaBanda();

    /**
     * Salva o diagnóstico. O avaliador é o usuário logado.
     *
     * @param diagnostico diagnóstico a salvar.
     * @param alunoId ID do aluno.
     * @return diagnóstico salvo.
     */
    Diagnostico save(Diagnostico diagnostico, Long alunoId);

    /**
     * Atualiza o diagnóstico. Só quem registrou ou a administração pode alterar.
     *
     * @param diagnostico diagnóstico com o ID preenchido.
     * @param alunoId ID do aluno.
     * @return diagnóstico atualizado.
     */
    Diagnostico update(Diagnostico diagnostico, Long alunoId);
}
