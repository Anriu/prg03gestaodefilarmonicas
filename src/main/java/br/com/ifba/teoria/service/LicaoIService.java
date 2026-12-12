package br.com.ifba.teoria.service;

import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.teoria.entity.Licao;
import br.com.ifba.teoria.entity.Questao;
import java.util.List;

/**
 * Interface de contrato para as regras de negócio de Licao.
 *
 * @author anriu
 */
public interface LicaoIService extends GenericService<Licao> {

    /**
     * @return lições publicadas, na ordem da trilha.
     */
    List<Licao> listarPublicadas();

    /**
     * Abre uma lição publicada (área pública).
     *
     * @param id ID da lição.
     * @return a lição.
     * @throws br.com.ifba.infrastructure.exception.NotFoundException se não existir ou não estiver publicada.
     */
    Licao abrirPublicada(Long id);

    /**
     * @param licaoId ID da lição.
     * @return questões da lição, na ordem do exercício.
     */
    List<Questao> questoesDa(Long licaoId);

    /**
     * Cria a trilha inicial de teoria, somente se ainda não existir nenhuma lição.
     *
     * @param licoes lições na ordem da trilha.
     * @param questoes questões, cada uma já ligada à sua lição.
     * @return {@code true} se a trilha foi criada; {@code false} se já havia lições.
     */
    boolean criarTrilhaInicial(List<Licao> licoes, List<Questao> questoes);
}
