package br.com.ifba.escola.repository;

import br.com.ifba.escola.entity.Diagnostico;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository responsável pelas operações de CRUD de Diagnostico.
 *
 * @author anriu
 */
@Repository
public interface DiagnosticoRepository extends JpaRepository<Diagnostico, Long> {

    /**
     * @param alunoId ID do aluno.
     * @return diagnósticos do aluno, do mais recente para o mais antigo.
     */
    List<Diagnostico> findByAlunoIdOrderByDataDescIdDesc(Long alunoId);

    /**
     * @return diagnósticos que indicam o aluno como pronto para a banda, do mais recente para o mais antigo.
     */
    List<Diagnostico> findByProntoParaBandaTrueOrderByDataDesc();
}
