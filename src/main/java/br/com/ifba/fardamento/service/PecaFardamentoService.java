package br.com.ifba.fardamento.service;

import br.com.ifba.fardamento.entity.PecaFardamento;
import br.com.ifba.fardamento.entity.TipoPecaFardamento;
import br.com.ifba.fardamento.repository.PecaFardamentoRepository;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Classe que implementa as regras de negócio de PecaFardamento.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class PecaFardamentoService extends GenericServiceImpl<PecaFardamento> implements PecaFardamentoIService {

    /** Acesso ao banco das peças de fardamento. */
    private final PecaFardamentoRepository pecaFardamentoRepository;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<PecaFardamento, Long> getRepository() {
        return pecaFardamentoRepository;
    }

    /** Lista as peças do tipo informado. */
    @Override
    public List<PecaFardamento> findByTipoPeca(TipoPecaFardamento tipoPeca) {
        return pecaFardamentoRepository.findByTipoPeca(tipoPeca);
    }

    /** Lista as peças do tamanho informado. */
    @Override
    public List<PecaFardamento> findByTamanho(String tamanho) {
        return pecaFardamentoRepository.findByTamanho(tamanho);
    }
}