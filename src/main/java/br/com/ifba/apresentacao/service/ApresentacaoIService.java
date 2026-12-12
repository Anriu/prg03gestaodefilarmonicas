package br.com.ifba.apresentacao.service;

import br.com.ifba.apresentacao.entity.Apresentacao;
import br.com.ifba.infrastructure.service.GenericService;
import java.util.List;

/**
 * Interface de contrato para as regras de negócio de Apresentacao.
 *
 * @author anriu
 */
public interface ApresentacaoIService extends GenericService<Apresentacao> {

    /**
     * Lista as apresentações de hoje em diante, da mais próxima para a mais distante.
     *
     * @return próximas apresentações.
     */
    List<Apresentacao> listarProximas();

    /**
     * Salva uma apresentação vinculando os músicos e as partituras informados pelos IDs.
     *
     * @param apresentacao apresentação a salvar.
     * @param musicoIds    IDs dos músicos; vazio/nulo para nenhum.
     * @param partituraIds IDs das partituras, na ordem de execução; vazio/nulo para nenhuma.
     * @return apresentação salva.
     */
    Apresentacao save(Apresentacao apresentacao, List<Long> musicoIds, List<Long> partituraIds);

    /**
     * Atualiza uma apresentação vinculando os músicos e as partituras informados pelos IDs.
     *
     * @param apresentacao apresentação com o ID preenchido.
     * @param musicoIds    IDs dos músicos; vazio/nulo para nenhum.
     * @param partituraIds IDs das partituras, na ordem de execução; vazio/nulo para nenhuma.
     * @return apresentação atualizada.
     */
    Apresentacao update(Apresentacao apresentacao, List<Long> musicoIds, List<Long> partituraIds);
}
