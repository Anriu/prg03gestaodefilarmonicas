package br.com.ifba.teoria.repository;

import br.com.ifba.teoria.entity.Licao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository responsável pelas operações de CRUD de Licao.
 *
 * @author anriu
 */
@Repository
public interface LicaoRepository extends JpaRepository<Licao, Long> {

    /**
     * @return lições publicadas, na ordem da trilha.
     */
    List<Licao> findByPublicadaTrueOrderByOrdemAsc();

    /**
     * @param ordem posição na trilha.
     * @return {@code true} se já existe lição nessa posição.
     */
    boolean existsByOrdem(Integer ordem);

    /**
     * @param ordem posição na trilha.
     * @param id    ID da lição que está sendo atualizada.
     * @return {@code true} se outra lição já ocupa a posição.
     */
    boolean existsByOrdemAndIdNot(Integer ordem, Long id);
}
