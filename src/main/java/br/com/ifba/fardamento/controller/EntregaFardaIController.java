package br.com.ifba.fardamento.controller;

import br.com.ifba.fardamento.entity.EntregaFarda;
import br.com.ifba.infrastructure.controller.GenericIController;
import java.util.List;

/**
 * Interface de contrato para o Controller de EntregaFarda.
 *
 * @author anriu
 */
public interface EntregaFardaIController extends GenericIController<EntregaFarda> {

    List<EntregaFarda> findByMusico(Long musicoId);

    List<EntregaFarda> listarDevolucoesAtrasadas();
}
