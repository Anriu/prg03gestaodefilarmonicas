package br.com.ifba.pessoa.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.instrumento.repository.InstrumentoRepository;
import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.pessoa.entity.Monitor;
import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.pessoa.repository.PessoaRepository;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de Pessoa.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class PessoaService extends GenericServiceImpl<Pessoa> implements PessoaIService {

    /** Acesso ao banco das pessoas. */
    private final PessoaRepository repository;
    /** Usado para buscar o instrumento do aluno pelo ID. */
    private final InstrumentoRepository instrumentoRepository;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Pessoa, Long> getRepository() {
        return repository;
    }

    /** Resolve o instrumento e o monitor pelos IDs e salva a pessoa. */
    @Override
    @Transactional
    public Pessoa save(Pessoa pessoa, Long instrumentoId, Long monitorId) {
        vincular(pessoa, instrumentoId, monitorId);
        return save(pessoa);
    }

    /** Resolve o instrumento e o monitor pelos IDs e atualiza a pessoa. */
    @Override
    @Transactional
    public Pessoa update(Pessoa pessoa, Long instrumentoId, Long monitorId) {
        vincular(pessoa, instrumentoId, monitorId);
        return update(pessoa);
    }

    /**
     * Atualiza uma pessoa, sem permitir trocar o tipo (Aluno, Musico, Monitor, Maestro).
     * Cada tipo fica em tabelas próprias (herança JOINED).
     *
     * @throws BusinessException se o tipo enviado for diferente do tipo salvo.
     */
    @Override
    @Transactional
    public Pessoa update(Pessoa pessoa) {
        if (pessoa.getId() != null) {
            repository.findById(pessoa.getId()).ifPresent(atual -> {
                if (Hibernate.unproxy(atual).getClass() != pessoa.getClass()) {
                    throw new BusinessException("Não é possível alterar o tipo da pessoa (atual: "
                            + atual.getTipo() + ").");
                }
            });
        }
        return super.update(pessoa);
    }

    /**
     * Converte os IDs recebidos no DTO em entidades. Toda a hierarquia
     * (Musico, Monitor, Maestro) deriva de {@link Aluno}, então os vínculos valem para todos.
     *
     * @throws BusinessException se o monitor for a própria pessoa ou não for um Monitor.
     */
    private void vincular(Pessoa pessoa, Long instrumentoId, Long monitorId) {
        if (!(pessoa instanceof Aluno aluno)) {
            return;
        }
        aluno.setInstrumento(buscarRelacionado(instrumentoRepository, instrumentoId, "Instrumento"));

        if (monitorId == null) {
            aluno.setMonitor(null);
            return;
        }
        if (Objects.equals(monitorId, aluno.getId())) {
            throw new BusinessException("Uma pessoa não pode ser monitora de si mesma.");
        }
        Pessoa monitor = buscarRelacionado(repository, monitorId, "Monitor");
        if (!(Hibernate.unproxy(monitor) instanceof Monitor monitorEncontrado)) {
            throw new BusinessException("A pessoa com ID " + monitorId + " não é um monitor.");
        }
        aluno.setMonitor(monitorEncontrado);
    }
}
