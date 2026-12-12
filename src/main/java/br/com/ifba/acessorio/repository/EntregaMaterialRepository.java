package br.com.ifba.acessorio.repository;

import br.com.ifba.acessorio.entity.EntregaMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository responsável pelas operações de CRUD de EntregaMaterial.
 *
 * @author anriu
 */
@Repository
public interface EntregaMaterialRepository extends JpaRepository<EntregaMaterial, Long> {

    /**
     * @param musicoId ID do músico.
     * @return entregas feitas ao músico.
     */
    List<EntregaMaterial> findByMusicoId(Long musicoId);
}
