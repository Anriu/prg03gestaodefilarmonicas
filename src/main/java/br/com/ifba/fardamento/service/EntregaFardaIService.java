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

    /**
     * Registra uma entrega vinculando o músico e as peças informados pelos IDs.
     *
     * @param entrega  entrega a salvar.
     * @param musicoId ID do músico que recebe as peças.
     * @param pecaIds  IDs das peças entregues.
     * @return entrega salva.
     */
    EntregaFarda save(EntregaFarda entrega, Long musicoId, List<Long> pecaIds);

    /**
     * Atualiza uma entrega vinculando o músico e as peças informados pelos IDs.
     *
     * @param entrega  entrega com o ID preenchido.
     * @param musicoId ID do músico que recebe as peças.
     * @param pecaIds  IDs das peças entregues.
     * @return entrega atualizada.
     */
    EntregaFarda update(EntregaFarda entrega, Long musicoId, List<Long> pecaIds);
}
