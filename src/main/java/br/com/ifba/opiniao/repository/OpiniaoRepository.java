package br.com.ifba.opiniao.repository;

import br.com.ifba.opiniao.dto.MediaRepertorioResponseDto;
import br.com.ifba.opiniao.entity.Opiniao;
import br.com.ifba.opiniao.entity.TipoOpiniao;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repository responsável pelas operações de CRUD de Opiniao.
 *
 * @author anriu
 */
@Repository
public interface OpiniaoRepository extends JpaRepository<Opiniao, Long> {

    /**
     * @param tipo     tipo da opinião.
     * @param pageable página e ordenação.
     * @return opiniões do tipo.
     */
    Page<Opiniao> findByTipo(TipoOpiniao tipo, Pageable pageable);

    /**
     * @param naipe    naipe do monitor.
     * @param pageable página e ordenação.
     * @return opiniões de alunos do naipe.
     */
    Page<Opiniao> findByNaipeIgnoreCase(String naipe, Pageable pageable);

    /**
     * @param naipe    naipe do monitor.
     * @param tipo     tipo da opinião.
     * @param pageable página e ordenação.
     * @return opiniões do tipo, de alunos do naipe.
     */
    Page<Opiniao> findByNaipeIgnoreCaseAndTipo(String naipe, TipoOpiniao tipo, Pageable pageable);

    /**
     * @param autorId ID do aluno.
     * @return opiniões identificadas que o aluno enviou, da mais recente para a mais antiga.
     */
    List<Opiniao> findByAutorIdOrderByDataEnvioDesc(Long autorId);

    /**
     * @return média e quantidade de avaliações de cada música, da maior média para a menor.
     */
    @Query("select new br.com.ifba.opiniao.dto.MediaRepertorioResponseDto(o.partitura.id, o.partitura.nome, avg(o.nota), count(o)) "
            + "from Opiniao o where o.tipo = br.com.ifba.opiniao.entity.TipoOpiniao.AVALIACAO_REPERTORIO and o.nota is not null "
            + "group by o.partitura.id, o.partitura.nome order by avg(o.nota) desc")
    List<MediaRepertorioResponseDto> calcularMediasDoRepertorio();
}
