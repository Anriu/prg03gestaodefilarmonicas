package br.com.ifba.fardamento.controller;

import br.com.ifba.fardamento.entity.PecaFardamento;
import br.com.ifba.fardamento.entity.TipoPecaFardamento;
import br.com.ifba.infrastructure.controller.GenericIController;

import java.util.List;

/**
 * Interface de contrato para o Controller de PecaFardamento.
 *
 * @author anriu
 */
public interface PecaFardamentoIController extends GenericIController<PecaFardamento> {
    List<PecaFardamento> findByTipoPeca(TipoPecaFardamento tipoPeca);
    List<PecaFardamento> findByTamanho(String tamanho);
}