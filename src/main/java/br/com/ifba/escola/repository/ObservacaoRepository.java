package br.com.ifba.escola.repository;

import br.com.ifba.escola.entity.Observacao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository responsável pelas operações de CRUD de Observacao.
 *
 * @author anriu
 */
@Repository
public interface ObservacaoRepository extends JpaRepository<Observacao, Long> {

    /**
     * @param alunoId ID do aluno.
     * @return observações do aluno, da mais recente para a mais antiga.
     */
    List<Observacao> findByAlunoIdOrderByDataDescIdDesc(Long alunoId);
}
