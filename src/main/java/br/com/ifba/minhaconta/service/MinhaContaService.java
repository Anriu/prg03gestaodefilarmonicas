package br.com.ifba.minhaconta.service;

import br.com.ifba.acessorio.entity.EntregaMaterial;
import br.com.ifba.acessorio.repository.EntregaMaterialRepository;
import br.com.ifba.apresentacao.entity.Apresentacao;
import br.com.ifba.apresentacao.repository.ApresentacaoRepository;
import br.com.ifba.escola.entity.Aula;
import br.com.ifba.escola.service.AulaIService;
import br.com.ifba.fardamento.entity.EntregaFarda;
import br.com.ifba.fardamento.repository.EntregaFardaRepository;
import br.com.ifba.infrastructure.arquivo.ArquivoIService;
import br.com.ifba.infrastructure.exception.ForbiddenException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import br.com.ifba.material.entity.ParteInstrumental;
import br.com.ifba.material.repository.ParteInstrumentalRepository;
import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.pessoa.entity.MusicoBanda;
import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.pessoa.repository.PessoaRepository;
import br.com.ifba.usuario.dto.SenhaPutRequestDto;
import br.com.ifba.usuario.dto.TokenGetResponseDto;
import br.com.ifba.usuario.entity.Perfil;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.service.UsuarioIService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementa as consultas do próprio usuário logado, filtrando os dados pelo perfil.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MinhaContaService implements MinhaContaIService {

    /** Dá o usuário logado e troca a senha. */
    private final UsuarioIService usuarioService;
    /** Partes instrumentais. */
    private final ParteInstrumentalRepository parteRepository;
    /** Apresentações. */
    private final ApresentacaoRepository apresentacaoRepository;
    /** Entregas de material. */
    private final EntregaMaterialRepository entregaMaterialRepository;
    /** Entregas de farda. */
    private final EntregaFardaRepository entregaFardaRepository;
    /** Alunos do monitor. */
    private final PessoaRepository pessoaRepository;
    /** Lê os PDFs das partes. */
    private final ArquivoIService arquivoService;
    /** Aulas da escola. */
    private final AulaIService aulaService;

    /** Devolve o usuário logado. */
    @Override
    public Usuario minhaConta() {
        return usuarioService.buscarLogado();
    }

    /** Devolve a pessoa ligada ao usuário logado. */
    @Override
    public Pessoa meuPerfil() {
        Pessoa pessoa = minhaConta().getPessoa();
        if (pessoa == null) {
            throw new NotFoundException("Seu usuário não está ligado a uma pessoa.");
        }
        return pessoa;
    }

    /** Troca a senha e devolve o token novo. */
    @Override
    @Transactional
    public TokenGetResponseDto alterarSenha(SenhaPutRequestDto dados) {
        return usuarioService.alterarSenha(dados);
    }

    /** Lista as partes que o perfil logado pode abrir. */
    @Override
    public List<ParteInstrumental> minhasPartes() {
        Usuario usuario = minhaConta();
        return switch (usuario.getPerfil()) {
            case ADMIN, MAESTRO -> parteRepository.findAll();
            case MONITOR, MUSICO -> {
                String naipe = naipeDe(usuario);
                yield naipe == null ? List.of() : parteRepository.findByNaipeIgnoreCase(naipe);
            }
            case ALUNO -> parteRepository.findByLiberadaParaAlunosTrue();
        };
    }

    /** Confere se a parte é do usuário e devolve o PDF. */
    @Override
    public Resource baixarMinhaParte(Long parteId) {
        ParteInstrumental parte = parteRepository.findById(parteId)
                .orElseThrow(() -> new NotFoundException("Parte instrumental com ID " + parteId + " não encontrado(a)."));
        if (!podeVer(minhaConta(), parte)) {
            throw new ForbiddenException("Esta parte não está entre as suas.");
        }
        return arquivoService.carregar(parte.getArquivo());
    }

    /** Lista as apresentações do usuário logado. */
    @Override
    public List<Apresentacao> minhasApresentacoes() {
        Usuario usuario = minhaConta();
        if (usuario.getPerfil() == Perfil.MUSICO || usuario.getPerfil() == Perfil.MONITOR) {
            return apresentacaoRepository.findByMusicosIdOrderByDataAscHorarioAsc(usuario.getPessoa().getId());
        }
        return apresentacaoRepository.findByDataGreaterThanEqualOrderByDataAscHorarioAsc(LocalDate.now());
    }

    /** Lista os materiais que o usuário recebeu. */
    @Override
    public List<EntregaMaterial> minhasEntregasMaterial() {
        Usuario usuario = minhaConta();
        return usuario.getPessoa() == null ? List.of()
                : entregaMaterialRepository.findByMusicoId(usuario.getPessoa().getId());
    }

    /** Lista as peças de farda que o usuário recebeu. */
    @Override
    public List<EntregaFarda> minhasEntregasFarda() {
        Usuario usuario = minhaConta();
        return usuario.getPessoa() == null ? List.of()
                : entregaFardaRepository.findByMusicoId(usuario.getPessoa().getId());
    }

    /** Lista os alunos do monitor logado. */
    @Override
    public List<Aluno> meusAlunos() {
        Usuario usuario = minhaConta();
        if (usuario.getPerfil() != Perfil.MONITOR) {
            throw new ForbiddenException("Só o monitor tem alunos vinculados.");
        }
        return pessoaRepository.findAlunosDoMonitor(usuario.getPessoa().getId());
    }

    /** Lista os músicos do naipe do monitor logado. */
    @Override
    public List<MusicoBanda> musicosDoMeuNaipe() {
        Usuario usuario = minhaConta();
        if (usuario.getPerfil() != Perfil.MONITOR) {
            throw new ForbiddenException("Só o monitor consulta os músicos do naipe.");
        }
        String naipe = naipeDe(usuario);
        return naipe == null ? List.of() : pessoaRepository.findMusicosDoNaipe(naipe);
    }

    /** Lista as próximas aulas do aluno (do monitor dele) ou do monitor logado. */
    @Override
    public List<Aula> minhasAulas() {
        Usuario usuario = minhaConta();
        Object pessoa = Hibernate.unproxy(usuario.getPessoa());
        return switch (usuario.getPerfil()) {
            case MONITOR -> aulaService.proximasDoMonitor(usuario.getPessoa().getId());
            case ALUNO -> pessoa instanceof Aluno aluno && aluno.getMonitor() != null
                    ? aulaService.proximasDoMonitor(aluno.getMonitor().getId())
                    : List.of();
            default -> List.of();
        };
    }

    /**
     * Confere se o usuário pode abrir a parte, com a mesma regra de {@link #minhasPartes()}.
     */
    private boolean podeVer(Usuario usuario, ParteInstrumental parte) {
        return switch (usuario.getPerfil()) {
            case ADMIN, MAESTRO -> true;
            case MONITOR, MUSICO -> {
                String naipe = naipeDe(usuario);
                yield naipe != null && naipe.equalsIgnoreCase(parte.getNaipe());
            }
            case ALUNO -> Boolean.TRUE.equals(parte.getLiberadaParaAlunos());
        };
    }

    /**
     * @return o naipe do músico ou monitor logado; {@code null} se não tiver.
     */
    private String naipeDe(Usuario usuario) {
        Object pessoa = Hibernate.unproxy(usuario.getPessoa());
        return pessoa instanceof MusicoBanda musico ? musico.getNaipe() : null;
    }
}
