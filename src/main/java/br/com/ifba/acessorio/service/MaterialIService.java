package br.com.ifba.acessorio.service;

import br.com.ifba.acessorio.entity.Material;
import br.com.ifba.infrastructure.service.GenericService;
import java.util.List;

/**
 * Interface de contrato para as regras de negócio de Material.
 *
 * @author anriu
 */
public interface MaterialIService extends GenericService<Material> {

    /**
     * Lista os materiais de um tipo.
     *
     * @param tipo tipo do material (ex.: "Palheta").
     * @return materiais encontrados.
     */
    List<Material> findByTipo(String tipo);

    /**
     * Lista os materiais com estoque baixo, para saber o que precisa ser comprado.
     *
     * @param limite quantidade a partir da qual o estoque é considerado baixo.
     * @return materiais com estoque menor ou igual ao limite.
     */
    List<Material> listarEstoqueBaixo(Integer limite);
}
