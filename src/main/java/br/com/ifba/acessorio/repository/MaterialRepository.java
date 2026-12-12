package br.com.ifba.acessorio.repository;

import br.com.ifba.acessorio.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository responsável pelas operações de CRUD de Material.
 *
 * @author anriu
 */
@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {

    /**
     * @param tipo tipo do material (ex.: "Palheta").
     * @return materiais do tipo informado.
     */
    List<Material> findByTipo(String tipo);

    /**
     * @param limite quantidade de referência.
     * @return materiais com estoque menor ou igual ao limite, do menor para o maior.
     */
    List<Material> findByQuantidadeEstoqueLessThanEqualOrderByQuantidadeEstoqueAsc(Integer limite);
}
