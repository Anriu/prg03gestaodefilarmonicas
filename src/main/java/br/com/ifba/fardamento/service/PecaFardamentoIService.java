package br.com.ifba.fardamento.service;

import br.com.ifba.fardamento.entity.PecaFardamento;
import br.com.ifba.fardamento.entity.TipoPecaFardamento;
import br.com.ifba.infrastructure.service.GenericService;

import java.util.List;

/**
 * Interface de contrato para as regras de negócio de PecaFardamento.
 *
 * @author anriu
 */
public interface PecaFardamentoIService extends GenericService<PecaFardamento> {
    /**
     * Lista as peças de um tipo.
     *
     * @param tipoPeca tipo da peça.
     * @return peças encontradas.
     */
    List<PecaFardamento> findByTipoPeca(TipoPecaFardamento tipoPeca);
    /**
     * Lista as peças de um tamanho.
     *
     * @param tamanho tamanho exato (ex.: "M").
     * @return peças encontradas.
     */
    List<PecaFardamento> findByTamanho(String tamanho);
}