package br.com.ifba.fardamento.repository;

import br.com.ifba.fardamento.entity.EntregaFarda;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository responsável pelas operações de CRUD de EntregaFarda.
 *
 * @author anriu
 */
@Repository
public interface EntregaFardaRepository extends JpaRepository<EntregaFarda, Long> {

    /**
     * @param musicoId ID do músico.
     * @return entregas feitas ao músico.
     */
    List<EntregaFarda> findByMusicoId(Long musicoId);

    /**
     * @param data data de referência.
     * @return entregas com devolução prevista antes da data informada.
     */
    List<EntregaFarda> findByDataDevolucaoPrevistaBefore(LocalDate data);
}
