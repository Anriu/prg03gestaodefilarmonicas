package br.com.ifba.material.repository;

import br.com.ifba.material.entity.Partitura;
import br.com.ifba.material.entity.TipoMusica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository responsável pelas operações de CRUD de Partitura.
 *
 * @author anriu
 */
@Repository
public interface PartituraRepository extends JpaRepository<Partitura, Long> {

    /**
     * @param nome trecho do nome (ignora maiúsculas/minúsculas).
     * @return partituras cujo nome contém o trecho.
     */
    List<Partitura> findByNomeContainingIgnoreCase(String nome);

    /**
     * @param compositor trecho do nome do compositor (ignora maiúsculas/minúsculas).
     * @return partituras do compositor.
     */
    List<Partitura> findByCompositorContainingIgnoreCase(String compositor);

    /**
     * @param tipo formato da obra.
     * @return partituras do formato informado.
     */
    List<Partitura> findByTipo(TipoMusica tipo);
}
