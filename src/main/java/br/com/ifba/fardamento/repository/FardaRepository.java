package br.com.ifba.fardamento.repository;

import br.com.ifba.fardamento.entity.Farda;
import br.com.ifba.fardamento.entity.TipoFarda;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository responsável pelas operações de CRUD de Farda.
 *
 * @author anriu
 */
@Repository
public interface FardaRepository extends JpaRepository<Farda, Long> {

    /**
     * @param tipoFarda modelo da farda (masculina/feminina).
     * @return fardas do modelo informado.
     */
    List<Farda> findByTipoFarda(TipoFarda tipoFarda);

    /**
     * @param nome trecho do nome do conjunto (ignora maiúsculas/minúsculas).
     * @return fardas cujo nome contém o trecho.
     */
    List<Farda> findByNomeContainingIgnoreCase(String nome);
}
