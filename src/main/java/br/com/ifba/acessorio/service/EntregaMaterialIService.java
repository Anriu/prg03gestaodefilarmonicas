package br.com.ifba.acessorio.service;

import br.com.ifba.acessorio.entity.EntregaMaterial;
import br.com.ifba.infrastructure.service.GenericService;
import java.util.List;

/**
 * Interface de contrato para as regras de negócio de EntregaMaterial.
 *
 * @author anriu
 */
public interface EntregaMaterialIService extends GenericService<EntregaMaterial> {

    /**
     * Lista as entregas de material feitas a um músico.
     *
     * @param musicoId ID do músico.
     * @return entregas do músico.
     */
    List<EntregaMaterial> findByMusico(Long musicoId);

    /**
     * Registra uma entrega, vinculando o músico e o material pelos IDs e descontando o estoque.
     *
     * @param entrega    entrega a salvar.
     * @param musicoId   ID do músico que recebe.
     * @param materialId ID do material entregue.
     * @return entrega salva.
     */
    EntregaMaterial save(EntregaMaterial entrega, Long musicoId, Long materialId);

    /**
     * Atualiza uma entrega. A quantidade antiga volta ao estoque e a nova é descontada.
     *
     * @param entrega    entrega com o ID preenchido.
     * @param musicoId   ID do músico que recebe.
     * @param materialId ID do material entregue.
     * @return entrega atualizada.
     */
    EntregaMaterial update(EntregaMaterial entrega, Long musicoId, Long materialId);
}
