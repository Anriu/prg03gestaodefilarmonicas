package br.com.ifba.material.repository;

import br.com.ifba.material.entity.ParteInstrumental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository responsável pelas operações de CRUD de ParteInstrumental.
 *
 * @author anriu
 */
@Repository
public interface ParteInstrumentalRepository extends JpaRepository<ParteInstrumental, Long> {

    /**
     * @param partituraId ID da partitura.
     * @return partes da partitura, em ordem de voz.
     */
    List<ParteInstrumental> findByPartituraIdOrderByVozAsc(Long partituraId);

    /**
     * @param naipe naipe (ignora maiúsculas/minúsculas).
     * @return partes destinadas ao naipe, de todas as partituras.
     */
    List<ParteInstrumental> findByNaipeIgnoreCase(String naipe);

    /**
     * @return partes liberadas para os alunos estudarem.
     */
    List<ParteInstrumental> findByLiberadaParaAlunosTrue();
}
