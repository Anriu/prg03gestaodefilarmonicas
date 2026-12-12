package br.com.ifba.opiniao.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.ForbiddenException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.material.repository.PartituraRepository;
import br.com.ifba.opiniao.dto.MediaRepertorioResponseDto;
import br.com.ifba.opiniao.entity.Opiniao;
import br.com.ifba.opiniao.entity.SituacaoOpiniao;
import br.com.ifba.opiniao.entity.TipoOpiniao;
import br.com.ifba.opiniao.repository.OpiniaoRepository;
import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.pessoa.entity.MusicoBanda;
import br.com.ifba.usuario.entity.Perfil;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.service.UsuarioIService;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de Opiniao.
 *
 * <p>Quem lê: administração e maestro leem todas; o monitor lê as do próprio naipe.
 * Opiniões anônimas nunca guardam o autor.</p>
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class OpiniaoService extends GenericServiceImpl<Opiniao> implements OpiniaoIService {

    /** Acesso ao banco das opiniões. */
    private final OpiniaoRepository opiniaoRepository;
    /** Usado para buscar a música avaliada. */
    private final PartituraRepository partituraRepository;
    /** Dá o usuário logado. */
    private final UsuarioIService usuarioService;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Opiniao, Long> getRepository() {
        return opiniaoRepository;
    }

    /**
     * Confere as regras do tipo, liga a música, define o naipe e o autor (ou nenhum autor,
     * se anônima) e grava como nova.
     */
    @Override
    @Transactional
    public Opiniao enviar(Opiniao opiniao, Long partituraId) {
        Aluno aluno = alunoLogado();
        if (opiniao.getTipo() == TipoOpiniao.AVALIACAO_REPERTORIO) {
            if (partituraId == null || opiniao.getNota() == null) {
                throw new BusinessException("A avaliação de repertório precisa da música (partituraId) e da nota.");
            }
            opiniao.setPartitura(buscarRelacionado(partituraRepository, partituraId, "Partitura"));
        } else {
            opiniao.setNota(null);
            opiniao.setPartitura(null);
        }
        boolean anonima = Boolean.TRUE.equals(opiniao.getAnonima());
        opiniao.setAnonima(anonima);
        opiniao.setAutor(anonima ? null : aluno);
        opiniao.setNaipe(naipeDo(aluno));
        opiniao.setSituacao(SituacaoOpiniao.NOVA);
        opiniao.setResposta(null);
        opiniao.setDataResposta(null);
        opiniao.setDataEnvio(LocalDateTime.now());
        return save(opiniao);
    }

    /** Lista as opiniões identificadas do aluno logado. */
    @Override
    public List<Opiniao> minhas() {
        return opiniaoRepository.findByAutorIdOrderByDataEnvioDesc(alunoLogado().getId());
    }

    /** Lista todas para administração e maestro; para o monitor, só as do naipe dele. */
    @Override
    public Page<Opiniao> listar(TipoOpiniao tipo, Pageable pageable) {
        Usuario logado = usuarioService.buscarLogado();
        if (logado.getPerfil() == Perfil.MONITOR) {
            String naipe = naipeDoMonitor(logado);
            return tipo == null ? opiniaoRepository.findByNaipeIgnoreCase(naipe, pageable)
                    : opiniaoRepository.findByNaipeIgnoreCaseAndTipo(naipe, tipo, pageable);
        }
        return tipo == null ? opiniaoRepository.findAll(pageable) : opiniaoRepository.findByTipo(tipo, pageable);
    }

    /** Busca a opinião e recusa com 403 se for de outro naipe (monitor). */
    @Override
    public Opiniao abrir(Long id) {
        Opiniao opiniao = findById(id);
        Usuario logado = usuarioService.buscarLogado();
        if (logado.getPerfil() == Perfil.MONITOR && !naipeDoMonitor(logado).equalsIgnoreCase(opiniao.getNaipe())) {
            throw new ForbiddenException("Esta opinião é de outro naipe.");
        }
        return opiniao;
    }

    /** Passa a opinião de nova para lida. */
    @Override
    @Transactional
    public Opiniao marcarComoLida(Long id) {
        Opiniao opiniao = abrir(id);
        if (opiniao.getSituacao() == SituacaoOpiniao.NOVA) {
            opiniao.setSituacao(SituacaoOpiniao.LIDA);
        }
        return opiniao;
    }

    /** Grava a resposta e marca como respondida. */
    @Override
    @Transactional
    public Opiniao responder(Long id, String resposta) {
        Opiniao opiniao = abrir(id);
        opiniao.setResposta(resposta);
        opiniao.setSituacao(SituacaoOpiniao.RESPONDIDA);
        opiniao.setDataResposta(LocalDateTime.now());
        return opiniao;
    }

    /** Devolve a média das avaliações de cada música. */
    @Override
    public List<MediaRepertorioResponseDto> mediasDoRepertorio() {
        return opiniaoRepository.calcularMediasDoRepertorio();
    }

    /**
     * @return o aluno ligado ao usuário logado.
     * @throws ForbiddenException se o usuário logado não for aluno.
     */
    private Aluno alunoLogado() {
        Usuario logado = usuarioService.buscarLogado();
        if (logado.getPerfil() != Perfil.ALUNO || !(Hibernate.unproxy(logado.getPessoa()) instanceof Aluno aluno)) {
            throw new ForbiddenException("Só alunos enviam opiniões por esta rota.");
        }
        return aluno;
    }

    /**
     * Naipe do aluno: o do próprio aluno, se já for músico, ou o do monitor que o acompanha.
     *
     * @return o naipe, ou {@code null} se não houver.
     */
    private String naipeDo(Aluno aluno) {
        if (aluno instanceof MusicoBanda musico && musico.getNaipe() != null) {
            return musico.getNaipe();
        }
        return aluno.getMonitor() == null ? null : aluno.getMonitor().getNaipe();
    }

    /**
     * @return o naipe do monitor logado.
     * @throws ForbiddenException se o monitor não tiver naipe cadastrado.
     */
    private String naipeDoMonitor(Usuario monitor) {
        Object pessoa = Hibernate.unproxy(monitor.getPessoa());
        if (!(pessoa instanceof MusicoBanda musico) || musico.getNaipe() == null) {
            throw new ForbiddenException("Seu cadastro de monitor não tem naipe definido.");
        }
        return musico.getNaipe();
    }
}
