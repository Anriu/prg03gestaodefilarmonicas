package br.com.ifba.material.service;

import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.material.entity.Estante;

import java.util.List;

/**
 * Interface de contrato para as regras de negócio de Estante.
 *
 * @author anriu
 */
public interface EstanteIService extends GenericService<Estante> {
    /**
     * Busca estantes pelo modelo.
     *
     * @param modelo trecho do modelo.
     * @return estantes encontradas.
     */
    List<Estante> findByModelo(String modelo);
}