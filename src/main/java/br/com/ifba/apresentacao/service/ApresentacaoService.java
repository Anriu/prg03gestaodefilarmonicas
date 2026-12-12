package br.com.ifba.apresentacao.service;

import br.com.ifba.apresentacao.entity.Apresentacao;
import br.com.ifba.apresentacao.repository.ApresentacaoRepository;
import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.material.entity.Partitura;
import br.com.ifba.material.repository.PartituraRepository;
import br.com.ifba.pessoa.entity.MusicoBanda;
import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.pessoa.repository.PessoaRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de Apresentacao.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class ApresentacaoService extends GenericServiceImpl<Apresentacao> implements ApresentacaoIService {

    /** Acesso ao banco das apresentações. */
    private final ApresentacaoRepository apresentacaoRepository;
    /** Usado para buscar os músicos pelos IDs. */
    private final PessoaRepository pessoaRepository;
    /** Usado para buscar as partituras pelos IDs. */
    private final PartituraRepository partituraRepository;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Apresentacao, Long> getRepository() {
        return apresentacaoRepository;
    }

    /** Lista as apresentações de hoje em diante. */
    @Override
    public List<Apresentacao> listarProximas() {
        return apresentacaoRepository.findByDataGreaterThanEqualOrderByDataAscHorarioAsc(LocalDate.now());
    }

    /** Resolve os músicos e as partituras pelos IDs e salva a apresentação. */
    @Override
    @Transactional
    public Apresentacao save(Apresentacao apresentacao, List<Long> musicoIds, List<Long> partituraIds) {
        vincular(apresentacao, musicoIds, partituraIds);
        return save(apresentacao);
    }

    /** Resolve os músicos e as partituras pelos IDs e atualiza a apresentação. */
    @Override
    @Transactional
    public Apresentacao update(Apresentacao apresentacao, List<Long> musicoIds, List<Long> partituraIds) {
        vincular(apresentacao, musicoIds, partituraIds);
        return update(apresentacao);
    }

    /**
     * Liga os músicos e o repertório à apresentação.
     * Só músicos da banda (MusicoBanda e Monitor) podem ser escalados, e o repertório
     * mantém a ordem em que os IDs foram enviados.
     *
     * @param apresentacao apresentação a preencher.
     * @param musicoIds    IDs dos músicos.
     * @param partituraIds IDs das partituras, na ordem de execução.
     */
    private void vincular(Apresentacao apresentacao, List<Long> musicoIds, List<Long> partituraIds) {
        List<MusicoBanda> musicos = new ArrayList<>();
        for (Pessoa pessoa : buscarRelacionados(pessoaRepository, musicoIds, "Músico")) {
            if (!(Hibernate.unproxy(pessoa) instanceof MusicoBanda musico)) {
                throw new BusinessException("A pessoa com ID " + pessoa.getId() + " não é um músico da banda.");
            }
            musicos.add(musico);
        }
        apresentacao.setMusicos(musicos);

        Map<Long, Partitura> porId = buscarRelacionados(partituraRepository, partituraIds, "Partitura").stream()
                .collect(Collectors.toMap(Partitura::getId, Function.identity()));
        List<Partitura> repertorio = new ArrayList<>();
        if (partituraIds != null) {
            partituraIds.stream().distinct().forEach(id -> repertorio.add(porId.get(id)));
        }
        apresentacao.setRepertorio(repertorio);
    }
}
