package br.com.ifba.material.service;

import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.instrumento.repository.InstrumentoRepository;
import br.com.ifba.material.entity.Partitura;
import br.com.ifba.material.repository.PartituraRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de Partitura.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class PartituraService extends GenericServiceImpl<Partitura> implements PartituraIService {

    private final PartituraRepository partituraRepository;
    private final InstrumentoRepository instrumentoRepository;

    @Override
    protected JpaRepository<Partitura, Long> getRepository() {
        return partituraRepository;
    }

    @Override
    public List<Partitura> findByNome(String nome) {
        return partituraRepository.findByNomeContainingIgnoreCase(nome);
    }

    @Override
    public List<Partitura> findByCompositor(String compositor) {
        return partituraRepository.findByCompositorContainingIgnoreCase(compositor);
    }

    @Override
    @Transactional
    public Partitura save(Partitura partitura, List<Long> instrumentoIds) {
        partitura.setInstrumentos(buscarRelacionados(instrumentoRepository, instrumentoIds, "Instrumento"));
        return save(partitura);
    }

    @Override
    @Transactional
    public Partitura update(Partitura partitura, List<Long> instrumentoIds) {
        partitura.setInstrumentos(buscarRelacionados(instrumentoRepository, instrumentoIds, "Instrumento"));
        return update(partitura);
    }
}
