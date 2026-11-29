package br.com.ifba.material.service;

import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.material.entity.Partitura;
import java.util.List;

/**
 * Interface de contrato para as regras de negócio de Partitura.
 *
 * @author anriu
 */
public interface PartituraIService extends GenericService<Partitura> {

    List<Partitura> findByNome(String nome);

    List<Partitura> findByCompositor(String compositor);

    /**
     * Salva uma partitura vinculando os instrumentos informados pelos IDs.
     *
     * @param partitura      partitura a salvar.
     * @param instrumentoIds IDs dos instrumentos; vazio/nulo para nenhum.
     * @return partitura salva.
     */
    Partitura save(Partitura partitura, List<Long> instrumentoIds);

    /**
     * Atualiza uma partitura vinculando os instrumentos informados pelos IDs.
     *
     * @param partitura      partitura com o ID preenchido.
     * @param instrumentoIds IDs dos instrumentos; vazio/nulo para nenhum.
     * @return partitura atualizada.
     */
    Partitura update(Partitura partitura, List<Long> instrumentoIds);
}
