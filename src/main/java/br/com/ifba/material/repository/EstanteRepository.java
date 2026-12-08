package br.com.ifba.material.repository;

import br.com.ifba.material.entity.Estante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository responsável pelas operações de CRUD de Estante.
 *
 * @author anriu
 */
@Repository
public interface EstanteRepository extends JpaRepository<Estante, Long> {
    /**
     * @param modelo trecho do modelo (ignora maiúsculas/minúsculas).
     * @return estantes cujo modelo contém o trecho.
     */
    List<Estante> findByModeloContainingIgnoreCase(String modelo);
}