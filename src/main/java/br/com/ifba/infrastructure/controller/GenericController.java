package br.com.ifba.infrastructure.controller;

import br.com.ifba.infrastructure.service.GenericService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ClassUtils;

/**
 * Implementação genérica dos Controllers: registra o log da operação
 * e delega ao Service.
 *
 * @author anriu
 * @param <T> Tipo da entidade.
 */
@Slf4j
public abstract class GenericController<T> implements GenericIController<T> {

    protected abstract GenericService<T> getService();

    /**
     * Nome da entidade para os logs (ex.: "InstrumentoService" -> "Instrumento").
     * {@code ClassUtils.getUserClass} ignora o proxy criado pelo Spring por causa
     * do {@code @Transactional}, que deixaria o nome como "InstrumentoService$$SpringCGLIB$$0".
     */
    private String getEntityName() {
        return ClassUtils.getUserClass(getService())
                .getSimpleName()
                .replace("Service", "");
    }

    @Override
    public T save(T entity) {

        log.info("Controller recebeu solicitação para salvar {}", getEntityName());

        return getService().save(entity);
    }

    @Override
    public T update(T entity) {

        log.info("Controller recebeu solicitação para atualizar {}", getEntityName());

        return getService().update(entity);
    }

    @Override
    public void delete(T entity) {

        log.info("Controller recebeu solicitação para remover {}", getEntityName());

        getService().delete(entity);
    }

    @Override
    public List<T> findAll() {

        log.info("Controller recebeu solicitação para listar {}", getEntityName());

        return getService().findAll();
    }

    @Override
    public T findById(Long id) {

        log.info("Controller recebeu solicitação para buscar {} ID {}", getEntityName(), id);

        return getService().findById(id);
    }

}
