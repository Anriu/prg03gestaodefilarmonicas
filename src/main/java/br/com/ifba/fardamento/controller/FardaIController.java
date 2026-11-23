package br.com.ifba.fardamento.controller;

import br.com.ifba.fardamento.entity.Farda;
import br.com.ifba.fardamento.entity.TipoFarda;
import br.com.ifba.infrastructure.controller.GenericIController;
import java.util.List;

/**
 * Interface de contrato para o Controller de Farda.
 *
 * @author anriu
 */
public interface FardaIController extends GenericIController<Farda> {

    List<Farda> findByTipoFarda(TipoFarda tipoFarda);

    List<Farda> findByNome(String nome);
}
