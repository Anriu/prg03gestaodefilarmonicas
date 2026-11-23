package br.com.ifba.infrastructure.service;

import java.util.List;

/**
 * Interface genérica responsável por definir as operações básicas de CRUD.
 *
 * @author anriu
 * @param <T> Tipo da entidade.
 */
public interface GenericService<T> {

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
     * @throws IllegalStateException se a entidade estiver em uso e não puder ser removida.
     */
    void delete(T entity);

    /**
     * Lista todas as entidades.
     *
     * @return lista (vazia se não houver registros).
     */
    List<T> findAll();

    /**
     * Busca uma entidade pelo ID.
     *
     * @param id identificador.
     * @return entidade encontrada ou {@code null} se não existir.
     */
    T findById(Long id);

}
