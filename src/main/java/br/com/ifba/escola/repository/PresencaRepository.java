package br.com.ifba.escola.repository;

import br.com.ifba.escola.entity.Presenca;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository responsável pelas operações de CRUD de Presenca (chamada).
 *
 * @author anriu
 */
@Repository
public interface PresencaRepository extends JpaRepository<Presenca, Long> {

    /**
     * @param aulaId ID da aula.
     * @return chamada da aula, em ordem de nome do aluno.
     */
    List<Presenca> findByAulaIdOrderByAlunoNomeAsc(Long aulaId);

    /**
     * @param aulaId  ID da aula.
     * @param alunoId ID do aluno.
     * @return o registro do aluno na chamada da aula, se já existir.
     */
    Optional<Presenca> findByAulaIdAndAlunoId(Long aulaId, Long alunoId);

    /**
     * @param alunoId ID do aluno.
     * @return todas as presenças do aluno, da aula mais recente para a mais antiga.
     */
    List<Presenca> findByAlunoIdOrderByAulaDataDesc(Long alunoId);

    /**
     * Apaga a chamada inteira de uma aula (usado ao excluir a aula).
     *
     * @param aulaId ID da aula.
     */
    void deleteByAulaId(Long aulaId);
}
