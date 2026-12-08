package br.com.ifba.instrumento.service;

import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.instrumento.entity.Instrumento;
import java.util.List;

/**
 * Interface de contrato para as regras de negócio de Instrumento.
 *
 * @author anriu
 */
public interface InstrumentoIService extends GenericService<Instrumento> {

    /**
     * Lista os instrumentos que não estão alocados a nenhum aluno
     * (rota {@code /instrumentos/listardisponiveis}).
     *
     * @return instrumentos disponíveis.
     */
    List<Instrumento> listarDisponiveis();
}
