package br.com.ifba.teoria.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.teoria.entity.Questao;
import br.com.ifba.teoria.repository.LicaoRepository;
import br.com.ifba.teoria.repository.QuestaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de Questao.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class QuestaoService extends GenericServiceImpl<Questao> implements QuestaoIService {

    /** Acesso ao banco das questões. */
    private final QuestaoRepository questaoRepository;
    /** Usado para buscar a lição pelo ID. */
    private final LicaoRepository licaoRepository;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Questao, Long> getRepository() {
        return questaoRepository;
    }

    /** Liga a lição, confere o gabarito e salva. */
    @Override
    @Transactional
    public Questao save(Questao questao, Long licaoId) {
        preparar(questao, licaoId);
        return save(questao);
    }

    /** Liga a lição, confere o gabarito e atualiza. */
    @Override
    @Transactional
    public Questao update(Questao questao, Long licaoId) {
        preparar(questao, licaoId);
        return update(questao);
    }

    /**
     * @throws BusinessException se a resposta correta não apontar para uma das alternativas.
     */
    private void preparar(Questao questao, Long licaoId) {
        questao.setLicao(buscarRelacionado(licaoRepository, licaoId, "Lição"));
        int quantidade = questao.getAlternativas() == null ? 0 : questao.getAlternativas().size();
        if (questao.getRespostaCorreta() == null || questao.getRespostaCorreta() >= quantidade) {
            throw new BusinessException("A resposta correta precisa ser a posição de uma das alternativas (0 a "
                    + (quantidade - 1) + ").");
        }
    }
}
