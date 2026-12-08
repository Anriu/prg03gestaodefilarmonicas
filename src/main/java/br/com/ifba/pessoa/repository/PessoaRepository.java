package br.com.ifba.pessoa.repository;

import br.com.ifba.pessoa.entity.Pessoa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository responsável pelas operações de CRUD de Pessoa.
 *
 * @author anriu
 */
@Repository
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {
    // Usa apenas os métodos herdados do JpaRepository.
}
