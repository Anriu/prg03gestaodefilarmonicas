package br.com.ifba.fardamento.service;

import br.com.ifba.fardamento.entity.EntregaFarda;
import br.com.ifba.fardamento.repository.EntregaFardaRepository;
import br.com.ifba.fardamento.repository.PecaFardamentoRepository;
import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.pessoa.entity.MusicoBanda;
import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.pessoa.repository.PessoaRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de EntregaFarda.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class EntregaFardaService extends GenericServiceImpl<EntregaFarda> implements EntregaFardaIService {

    /** Acesso ao banco das entregas. */
    private final EntregaFardaRepository entregaFardaRepository;
    /** Usado para buscar o músico pelo ID. */
    private final PessoaRepository pessoaRepository;
    /** Usado para buscar as peças pelos IDs. */
    private final PecaFardamentoRepository pecaFardamentoRepository;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<EntregaFarda, Long> getRepository() {
        return entregaFardaRepository;
    }

    /** Resolve o músico e as peças pelos IDs e salva a entrega. */
    @Override
    @Transactional
    public EntregaFarda save(EntregaFarda entrega, Long musicoId, List<Long> pecaIds) {
        vincular(entrega, musicoId, pecaIds);
        return save(entrega);
    }

    /** Resolve o músico e as peças pelos IDs e atualiza a entrega. */
    @Override
    @Transactional
    public EntregaFarda update(EntregaFarda entrega, Long musicoId, List<Long> pecaIds) {
        vincular(entrega, musicoId, pecaIds);
        return update(entrega);
    }

    /**
     * Registra uma entrega. Se a data de entrega não for informada, usa a data de hoje.
     *
     * @throws BusinessException se o músico não for informado ou se a
     *                           devolução prevista for anterior à entrega.
     */
    @Override
    @Transactional
    public EntregaFarda save(EntregaFarda entrega) {
        validar(entrega);
        return super.save(entrega);
    }

    /**
     * Atualiza uma entrega aplicando as mesmas validações do cadastro.
     */
    @Override
    @Transactional
    public EntregaFarda update(EntregaFarda entrega) {
        validar(entrega);
        return super.update(entrega);
    }

    /** Lista as entregas feitas ao músico informado. */
    @Override
    public List<EntregaFarda> findByMusico(Long musicoId) {
        return entregaFardaRepository.findByMusicoId(musicoId);
    }

    /** Lista as entregas com devolução prevista antes de hoje. */
    @Override
    public List<EntregaFarda> listarDevolucoesAtrasadas() {
        return entregaFardaRepository.findByDataDevolucaoPrevistaBefore(LocalDate.now());
    }

    /**
     * Converte os IDs recebidos no DTO em entidades.
     *
     * @throws BusinessException se o músico não for informado ou não for um músico da banda.
     */
    private void vincular(EntregaFarda entrega, Long musicoId, List<Long> pecaIds) {
        if (musicoId == null) {
            throw new BusinessException("A entrega precisa de um músico (musicoId).");
        }
        Pessoa pessoa = buscarRelacionado(pessoaRepository, musicoId, "Músico");
        // Monitor também é MusicoBanda, então pode receber farda.
        if (!(Hibernate.unproxy(pessoa) instanceof MusicoBanda musico)) {
            throw new BusinessException("A pessoa com ID " + musicoId + " não é um músico da banda.");
        }
        entrega.setMusico(musico);
        entrega.setPecasEntregues(buscarRelacionados(pecaFardamentoRepository, pecaIds, "Peça de fardamento"));
    }

    /**
     * Valida a entrega antes de salvar: exige o músico, usa a data de hoje se a entrega
     * vier sem data e impede devolução prevista anterior à entrega.
     *
     * @param entrega entrega a validar.
     */
    private void validar(EntregaFarda entrega) {
        if (entrega.getMusico() == null) {
            throw new BusinessException("A entrega precisa de um músico.");
        }
        if (entrega.getDataEntrega() == null) {
            entrega.setDataEntrega(LocalDate.now());
        }
        // Uma devolução prevista antes da própria entrega indica erro de digitação.
        if (entrega.getDataDevolucaoPrevista() != null
                && entrega.getDataDevolucaoPrevista().isBefore(entrega.getDataEntrega())) {
            throw new BusinessException("A devolução prevista não pode ser anterior à data de entrega.");
        }
    }
}
