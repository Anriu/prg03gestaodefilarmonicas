package br.com.ifba.teoria.repository;

import br.com.ifba.teoria.entity.TentativaExercicio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository responsável pelas operações de CRUD de TentativaExercicio.
 *
 * @author anriu
 */
@Repository
public interface TentativaExercicioRepository extends JpaRepository<TentativaExercicio, Long> {

    /**
     * @param alunoId ID do aluno.
     * @return tentativas do aluno, da mais recente para a mais antiga.
     */
    List<TentativaExercicio> findByAlunoIdOrderByDataHoraDesc(Long alunoId);
}
