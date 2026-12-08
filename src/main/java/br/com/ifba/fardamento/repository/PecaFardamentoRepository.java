package br.com.ifba.fardamento.repository;

import br.com.ifba.fardamento.entity.PecaFardamento;
import br.com.ifba.fardamento.entity.TipoPecaFardamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository responsável pelas operações de CRUD de PecaFardamento.
 *
 * @author anriu
 */
@Repository
public interface PecaFardamentoRepository extends JpaRepository<PecaFardamento, Long> {
    /**
     * @param tipoPeca tipo da peça.
     * @return peças do tipo informado.
     */
    List<PecaFardamento> findByTipoPeca(TipoPecaFardamento tipoPeca);
    /**
     * @param tamanho tamanho exato (ex.: "M").
     * @return peças do tamanho informado.
     */
    List<PecaFardamento> findByTamanho(String tamanho);
}