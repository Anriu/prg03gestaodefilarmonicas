package br.com.ifba.instrumento.controller;

import br.com.ifba.instrumento.entity.Instrumento;
import br.com.ifba.infrastructure.controller.GenericIController;
import java.util.List;

/**
 * Interface de contrato para o Controller de Instrumento.
 *
 * @author anriu
 */

public interface InstrumentoIController extends GenericIController<Instrumento>{

    List<Instrumento> listarDisponiveis();
    
}