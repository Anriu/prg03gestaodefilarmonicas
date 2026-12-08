package br.com.ifba.instrumento.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.instrumento.entity.Instrumento;
import br.com.ifba.instrumento.repository.InstrumentoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de Instrumento.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class InstrumentoService extends GenericServiceImpl<Instrumento> implements InstrumentoIService {

    /** Acesso ao banco dos instrumentos. */
    private final InstrumentoRepository repository;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Instrumento, Long> getRepository() {
        return repository;
    }

    /** Lista os instrumentos que nenhum aluno está usando. */
    @Override
    public List<Instrumento> listarDisponiveis() {
        return repository.listarDisponiveis();
    }

    /**
     * Atualiza um instrumento, sem permitir trocar a família (Madeira, Metal, Percussão).
     * Cada família fica numa tabela própria (herança JOINED) e o Hibernate não converte
     * um registro de uma subclasse em outra.
     *
     * @throws BusinessException se o tipo enviado for diferente do tipo salvo.
     */
    @Override
    @Transactional
    public Instrumento update(Instrumento instrumento) {
        if (instrumento.getId() != null) {
            repository.findById(instrumento.getId()).ifPresent(atual -> {
                if (Hibernate.unproxy(atual).getClass() != instrumento.getClass()) {
                    throw new BusinessException("Não é possível alterar o tipo do instrumento (atual: "
                            + atual.getTipo() + "). Exclua e cadastre novamente.");
                }
            });
        }
        return super.update(instrumento);
    }

    /**
     * Impede excluir um instrumento em uso. Sem essa checagem o banco recusa a
     * exclusão por chave estrangeira e quem chamou recebe um erro técnico sem explicação.
     *
     * @throws BusinessException se o instrumento estiver com um aluno ou em uma partitura.
     */
    @Override
    @Transactional
    public void delete(Instrumento instrumento) {
        if (repository.estaAlocadoAAluno(instrumento.getId())) {
            throw new BusinessException("O instrumento está alocado a um aluno e não pode ser excluído.");
        }
        if (repository.estaEmPartitura(instrumento.getId())) {
            throw new BusinessException("O instrumento está vinculado a partituras e não pode ser excluído.");
        }
        super.delete(instrumento);
    }
}
