package br.com.ifba.fardamento.service;

import br.com.ifba.fardamento.entity.Farda;
import br.com.ifba.fardamento.entity.TipoFarda;
import br.com.ifba.fardamento.repository.FardaRepository;
import br.com.ifba.fardamento.repository.PecaFardamentoRepository;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de Farda.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class FardaService extends GenericServiceImpl<Farda> implements FardaIService {

    /** Acesso ao banco das fardas. */
    private final FardaRepository fardaRepository;
    /** Usado para buscar as peças pelos IDs. */
    private final PecaFardamentoRepository pecaFardamentoRepository;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Farda, Long> getRepository() {
        return fardaRepository;
    }

    /** Lista as fardas do modelo informado. */
    @Override
    public List<Farda> findByTipoFarda(TipoFarda tipoFarda) {
        return fardaRepository.findByTipoFarda(tipoFarda);
    }

    /** Busca fardas cujo nome contém o trecho informado. */
    @Override
    public List<Farda> findByNome(String nome) {
        return fardaRepository.findByNomeContainingIgnoreCase(nome);
    }

    /** Resolve as peças pelos IDs e salva a farda. */
    @Override
    @Transactional
    public Farda save(Farda farda, List<Long> pecaIds) {
        farda.setPecas(buscarRelacionados(pecaFardamentoRepository, pecaIds, "Peça de fardamento"));
        return save(farda);
    }

    /** Resolve as peças pelos IDs e atualiza a farda. */
    @Override
    @Transactional
    public Farda update(Farda farda, List<Long> pecaIds) {
        farda.setPecas(buscarRelacionados(pecaFardamentoRepository, pecaIds, "Peça de fardamento"));
        return update(farda);
    }
}
