package br.com.ifba.infrastructure.service;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementação genérica das operações básicas de CRUD.
 *
 * <p>Leituras rodam em transação somente leitura e escritas em transação
 * própria, garantindo que um erro no meio da operação desfaça tudo.</p>
 *
 * @author anriu
 * @param <T> Tipo da entidade.
 */
@Transactional(readOnly = true)
public abstract class GenericServiceImpl<T> implements GenericService<T> {

    /**
     * Retorna o repositório responsável pela entidade.
     *
     * @return JpaRepository da entidade.
     */
    protected abstract JpaRepository<T, Long> getRepository();

    @Override
    @Transactional
    public T save(T entity) {
        return getRepository().save(entity);
    }

    @Override
    @Transactional
    public T update(T entity) {
        return getRepository().save(entity);
    }

    @Override
    @Transactional
    public void delete(T entity) {
        getRepository().delete(entity);
    }

    @Override
    public List<T> findAll() {
        return getRepository().findAll();
    }

    @Override
    public T findById(Long id) {
        // Contrato original mantido: null quando não encontrado.
        return getRepository().findById(id).orElse(null);
    }

}
