package br.com.ifba.pessoa.repository;

import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.pessoa.entity.MusicoBanda;
import br.com.ifba.pessoa.entity.Pessoa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository responsável pelas operações de CRUD de Pessoa.
 *
 * @author anriu
 */
@Repository
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {

    /**
     * @param monitorId ID do monitor.
     * @return alunos acompanhados pelo monitor, em ordem de nome.
     */
    @Query("select a from Aluno a where a.monitor.id = :monitorId order by a.nome")
    List<Aluno> findAlunosDoMonitor(@Param("monitorId") Long monitorId);

    /**
     * @param naipe naipe procurado (ignora maiúsculas).
     * @return músicos e monitores do naipe, em ordem de nome.
     */
    @Query("select m from MusicoBanda m where lower(m.naipe) = lower(:naipe) order by m.nome")
    List<MusicoBanda> findMusicosDoNaipe(@Param("naipe") String naipe);
}
