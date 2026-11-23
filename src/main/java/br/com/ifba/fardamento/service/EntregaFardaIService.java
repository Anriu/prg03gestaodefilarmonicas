package br.com.ifba.fardamento.service;

import br.com.ifba.fardamento.entity.EntregaFarda;
import br.com.ifba.infrastructure.service.GenericService;
import java.util.List;

/**
 * Interface de contrato para as regras de negócio de EntregaFarda.
 *
 * @author anriu
 */
public interface EntregaFardaIService extends GenericService<EntregaFarda> {

    /**
     * Lista as entregas de farda feitas a um músico.
     *
     * @param musicoId ID do músico.
     * @return entregas do músico.
     */
    List<EntregaFarda> findByMusico(Long musicoId);

    /**
     * Lista as entregas cuja data prevista de devolução já passou.
     *
     * @return entregas com devolução atrasada.
     */
    List<EntregaFarda> listarDevolucoesAtrasadas();
}
