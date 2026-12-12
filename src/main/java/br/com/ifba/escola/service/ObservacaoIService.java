package br.com.ifba.escola.service;

import br.com.ifba.escola.entity.Observacao;
import br.com.ifba.infrastructure.service.GenericService;
import java.util.List;

/**
 * Interface de contrato para as regras de negócio de Observacao.
 *
 * @author anriu
 */
public interface ObservacaoIService extends GenericService<Observacao> {

    /**
     * Lista as observações do aluno, conferindo se o usuário logado pode vê-las.
     *
     * @param alunoId ID do aluno.
     * @return observações do aluno, das mais recentes para as mais antigas.
     */
    List<Observacao> findByAluno(Long alunoId);

    /**
     * Salva a observação. O autor é o usuário logado.
     *
     * @param observacao observação a salvar.
     * @param alunoId ID do aluno.
     * @return observação salva.
     */
    Observacao save(Observacao observacao, Long alunoId);

    /**
     * Atualiza a observação. Só quem registrou ou a administração pode alterar.
     *
     * @param observacao observação com o ID preenchido.
     * @param alunoId ID do aluno.
     * @return observação atualizada.
     */
    Observacao update(Observacao observacao, Long alunoId);
}
