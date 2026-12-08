package br.com.ifba.infrastructure.service;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public abstract class GenericServiceImpl<T extends PersistenceEntity> implements GenericService<T> {

    /**
     * Retorna o repositório responsável pela entidade.
     *
     * @return JpaRepository da entidade.
     */
    protected abstract JpaRepository<T, Long> getRepository();

    /**
     * Salva uma nova entidade.
     *
     * @param entity entidade a salvar.
     * @return entidade salva (com ID).
     */
    @Override
    @Transactional
    public T save(T entity) {
        return getRepository().save(entity);
    }

    /**
     * Atualiza uma entidade existente.
     *
     * @throws BusinessException se o ID não for informado.
     * @throws NotFoundException se não existir registro com o ID informado.
     */
    @Override
    @Transactional
    public T update(T entity) {
        if (entity.getId() == null) {
            throw new BusinessException("O id é obrigatório para atualizar um registro.");
        }
        // Sem essa checagem, o save com um ID inexistente criaria um registro novo.
        if (!getRepository().existsById(entity.getId())) {
            throw new NotFoundException(nomeEntidade() + " com ID " + entity.getId() + " não encontrado(a).");
        }
        return getRepository().save(entity);
    }

    /**
     * Remove uma entidade. Se ela ainda for referenciada por outra tabela, o banco recusa
     * e o {@code ApiExceptionHandler} devolve 409.
     *
     * @param entity entidade a remover.
     */
    @Override
    @Transactional
    public void delete(T entity) {
        getRepository().delete(entity);
    }

    /**
     * Lista as entidades de forma paginada, usando o {@code findAll(Pageable)} do JpaRepository.
     *
     * @param pageable número da página, tamanho e ordenação.
     * @return página de entidades.
     */
    @Override
    public Page<T> findAll(Pageable pageable) {
        return getRepository().findAll(pageable);
    }

    /**
     * Busca uma entidade pelo ID.
     *
     * @throws NotFoundException se não existir registro com o ID informado.
     */
    @Override
    public T findById(Long id) {
        return getRepository().findById(id)
                .orElseThrow(() -> new NotFoundException(nomeEntidade() + " com ID " + id + " não encontrado(a)."));
    }

    /**
     * Busca uma entidade relacionada pelo ID (ex.: o instrumento de um aluno).
     * Usado pelos Services para transformar os IDs recebidos nos DTOs em entidades.
     *
     * @param repository repositório da entidade relacionada.
     * @param id         ID informado; {@code null} significa "sem vínculo".
     * @param nome       nome da entidade para a mensagem de erro (ex.: "Instrumento").
     * @return a entidade encontrada, ou {@code null} se o ID for nulo.
     * @throws NotFoundException se o ID não existir.
     */
    protected <E> E buscarRelacionado(JpaRepository<E, Long> repository, Long id, String nome) {
        if (id == null) {
            return null;
        }
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(nome + " com ID " + id + " não encontrado(a)."));
    }

    /**
     * Busca várias entidades relacionadas pelos IDs (ex.: as peças de uma farda).
     *
     * @param repository repositório da entidade relacionada.
     * @param ids        IDs informados; {@code null} ou vazio resulta em lista vazia.
     * @param nome       nome da entidade para a mensagem de erro (ex.: "Peça de fardamento").
     * @return lista com as entidades encontradas.
     * @throws NotFoundException se algum ID não existir (a operação inteira é recusada).
     */
    protected <E extends PersistenceEntity> List<E> buscarRelacionados(JpaRepository<E, Long> repository,
                                                                       List<Long> ids, String nome) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        List<E> encontrados = repository.findAllById(ids);
        List<Long> idsEncontrados = encontrados.stream().map(PersistenceEntity::getId).toList();
        List<Long> inexistentes = ids.stream().distinct().filter(id -> !idsEncontrados.contains(id)).toList();
        if (!inexistentes.isEmpty()) {
            throw new NotFoundException(nome + " não encontrado(a) para o(s) ID(s): " + inexistentes + ".");
        }
        return new ArrayList<>(encontrados);
    }

    /**
     * Nome da entidade para as mensagens de erro (ex.: "InstrumentoService" -> "Instrumento").
     */
    private String nomeEntidade() {
        return getClass().getSimpleName().replace("Service", "");
    }

}
