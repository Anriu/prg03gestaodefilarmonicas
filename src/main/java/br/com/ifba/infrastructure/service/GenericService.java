package br.com.ifba.infrastructure.service;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interface genérica responsável por definir as operações básicas de CRUD.
 *
 * @author anriu
 * @param <T> Tipo da entidade.
 */
public interface GenericService<T extends PersistenceEntity> {

    /**
     * Salva uma nova entidade.
     *
     * @param entity entidade a salvar.
     * @return entidade salva (com ID).
     */
    T save(T entity);

    /**
     * Atualiza uma entidade existente.
     *
     * @param entity entidade com ID preenchido.
     * @return entidade atualizada.
     */
    T update(T entity);

    /**
     * Remove uma entidade.
     *
     * @param entity entidade a remover.
     * @throws BusinessException se a entidade estiver em uso e não puder ser removida.
     */
    void delete(T entity);

    /**
     * Lista as entidades de forma paginada.
     *
     * @param pageable número da página, tamanho e ordenação.
     * @return página de entidades (vazia se não houver registros).
     */
    Page<T> findAll(Pageable pageable);

    /**
     * Busca uma entidade pelo ID.
     *
     * @param id identificador.
     * @return entidade encontrada.
     * @throws NotFoundException se não existir.
     */
    T findById(Long id);

}
