package br.com.ifba.teoria.repository;

import br.com.ifba.teoria.entity.Questao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository responsável pelas operações de CRUD de Questao.
 *
 * @author anriu
 */
@Repository
public interface QuestaoRepository extends JpaRepository<Questao, Long> {

    /**
     * @param licaoId ID da lição.
     * @return questões da lição, na ordem do exercício.
     */
    List<Questao> findByLicaoIdOrderByOrdemAscIdAsc(Long licaoId);
}
