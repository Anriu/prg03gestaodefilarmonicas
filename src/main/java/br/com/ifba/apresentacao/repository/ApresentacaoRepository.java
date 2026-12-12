package br.com.ifba.apresentacao.repository;

import br.com.ifba.apresentacao.entity.Apresentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository responsável pelas operações de CRUD de Apresentacao.
 *
 * @author anriu
 */
@Repository
public interface ApresentacaoRepository extends JpaRepository<Apresentacao, Long> {

    /**
     * @param data data de referência.
     * @return apresentações a partir da data informada, da mais próxima para a mais distante.
     */
    List<Apresentacao> findByDataGreaterThanEqualOrderByDataAscHorarioAsc(LocalDate data);

    /**
     * @param musicoId ID do músico.
     * @return apresentações em que o músico foi escalado, por data.
     */
    List<Apresentacao> findByMusicosIdOrderByDataAscHorarioAsc(Long musicoId);
}
