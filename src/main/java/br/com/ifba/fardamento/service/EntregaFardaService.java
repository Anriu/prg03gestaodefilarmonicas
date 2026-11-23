package br.com.ifba.fardamento.service;

import br.com.ifba.fardamento.entity.EntregaFarda;
import br.com.ifba.fardamento.repository.EntregaFardaRepository;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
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

    private final EntregaFardaRepository entregaFardaRepository;

    @Override
    protected JpaRepository<EntregaFarda, Long> getRepository() {
        return entregaFardaRepository;
    }

    /**
     * Registra uma entrega. Se a data de entrega não for informada, usa a data de hoje.
     *
     * @throws IllegalArgumentException se o músico não for informado ou se a
     *                                  devolução prevista for anterior à entrega.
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

    @Override
    public List<EntregaFarda> findByMusico(Long musicoId) {
        return entregaFardaRepository.findByMusicoId(musicoId);
    }

    @Override
    public List<EntregaFarda> listarDevolucoesAtrasadas() {
        return entregaFardaRepository.findByDataDevolucaoPrevistaBefore(LocalDate.now());
    }

    private void validar(EntregaFarda entrega) {
        if (entrega.getMusico() == null) {
            throw new IllegalArgumentException("A entrega precisa de um músico.");
        }
        if (entrega.getDataEntrega() == null) {
            entrega.setDataEntrega(LocalDate.now());
        }
        // Uma devolução prevista antes da própria entrega indica erro de digitação.
        if (entrega.getDataDevolucaoPrevista() != null
                && entrega.getDataDevolucaoPrevista().isBefore(entrega.getDataEntrega())) {
            throw new IllegalArgumentException("A devolução prevista não pode ser anterior à data de entrega.");
        }
    }
}
