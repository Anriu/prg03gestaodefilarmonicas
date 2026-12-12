package br.com.ifba.teoria.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.teoria.entity.Licao;
import br.com.ifba.teoria.entity.Questao;
import br.com.ifba.teoria.repository.LicaoRepository;
import br.com.ifba.teoria.repository.QuestaoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de Licao.
 * Uma lição com questões não pode ser excluída: o banco recusa e a API devolve 409.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class LicaoService extends GenericServiceImpl<Licao> implements LicaoIService {

    /** Acesso ao banco das lições. */
    private final LicaoRepository licaoRepository;
    /** Acesso ao banco das questões. */
    private final QuestaoRepository questaoRepository;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Licao, Long> getRepository() {
        return licaoRepository;
    }

    /** Confere se a posição na trilha está livre e salva. */
    @Override
    @Transactional
    public Licao save(Licao licao) {
        if (licaoRepository.existsByOrdem(licao.getOrdem())) {
            throw new BusinessException("Já existe uma lição na posição " + licao.getOrdem() + " da trilha.");
        }
        if (licao.getPublicada() == null) {
            licao.setPublicada(false);
        }
        return super.save(licao);
    }

    /** Confere se nenhuma outra lição ocupa a posição e atualiza. */
    @Override
    @Transactional
    public Licao update(Licao licao) {
        if (licao.getId() != null && licaoRepository.existsByOrdemAndIdNot(licao.getOrdem(), licao.getId())) {
            throw new BusinessException("Já existe outra lição na posição " + licao.getOrdem() + " da trilha.");
        }
        if (licao.getPublicada() == null) {
            licao.setPublicada(false);
        }
        return super.update(licao);
    }

    /** Lista as lições publicadas na ordem da trilha. */
    @Override
    public List<Licao> listarPublicadas() {
        return licaoRepository.findByPublicadaTrueOrderByOrdemAsc();
    }

    /** Busca a lição e trata a não publicada como inexistente (404). */
    @Override
    public Licao abrirPublicada(Long id) {
        return licaoRepository.findById(id)
                .filter(l -> Boolean.TRUE.equals(l.getPublicada()))
                .orElseThrow(() -> new NotFoundException("Lição com ID " + id + " não encontrado(a)."));
    }

    /** Lista as questões da lição na ordem do exercício. */
    @Override
    public List<Questao> questoesDa(Long licaoId) {
        return questaoRepository.findByLicaoIdOrderByOrdemAscIdAsc(licaoId);
    }

    /** Salva as lições e depois as questões, numa única transação, se o banco ainda não tiver lições. */
    @Override
    @Transactional
    public boolean criarTrilhaInicial(List<Licao> licoes, List<Questao> questoes) {
        if (licaoRepository.count() > 0) {
            return false;
        }
        licaoRepository.saveAll(licoes);
        questaoRepository.saveAll(questoes);
        return true;
    }
}
