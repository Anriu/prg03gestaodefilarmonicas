package br.com.ifba.instrumento.service;

import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.instrumento.entity.Instrumento;
import br.com.ifba.instrumento.repository.InstrumentoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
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

    private final InstrumentoRepository repository;

    @Override
    protected JpaRepository<Instrumento, Long> getRepository() {
        return repository;
    }

    @Override
    public List<Instrumento> listarDisponiveis() {
        return repository.listarDisponiveis();
    }

    /**
     * Impede excluir um instrumento em uso. Sem essa checagem o banco recusa a
     * exclusão por chave estrangeira e quem chamou recebe um erro técnico sem explicação.
     *
     * @throws IllegalStateException se o instrumento estiver com um aluno ou em uma partitura.
     */
    @Override
    @Transactional
    public void delete(Instrumento instrumento) {
        if (repository.estaAlocadoAAluno(instrumento.getId())) {
            throw new IllegalStateException("O instrumento está alocado a um aluno e não pode ser excluído.");
        }
        if (repository.estaEmPartitura(instrumento.getId())) {
            throw new IllegalStateException("O instrumento está vinculado a partituras e não pode ser excluído.");
        }
        super.delete(instrumento);
    }
}
