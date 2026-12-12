package br.com.ifba.teoria.service;

import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.teoria.entity.Questao;

/**
 * Interface de contrato para as regras de negócio de Questao.
 *
 * @author anriu
 */
public interface QuestaoIService extends GenericService<Questao> {

    /**
     * Salva a questão na lição informada.
     *
     * @param questao questão a salvar.
     * @param licaoId ID da lição.
     * @return questão salva.
     */
    Questao save(Questao questao, Long licaoId);

    /**
     * Atualiza a questão.
     *
     * @param questao questão com o ID preenchido.
     * @param licaoId ID da lição.
     * @return questão atualizada.
     */
    Questao update(Questao questao, Long licaoId);
}
