package br.com.ifba.fardamento.service;

import br.com.ifba.fardamento.entity.Farda;
import br.com.ifba.fardamento.entity.TipoFarda;
import br.com.ifba.infrastructure.service.GenericService;
import java.util.List;

/**
 * Interface de contrato para as regras de negócio de Farda.
 *
 * @author anriu
 */
public interface FardaIService extends GenericService<Farda> {

    /**
     * Lista as fardas de um modelo.
     *
     * @param tipoFarda modelo (masculina/feminina).
     * @return fardas encontradas.
     */
    List<Farda> findByTipoFarda(TipoFarda tipoFarda);

    /**
     * Busca fardas pelo nome do conjunto.
     *
     * @param nome trecho do nome.
     * @return fardas encontradas.
     */
    List<Farda> findByNome(String nome);
}
