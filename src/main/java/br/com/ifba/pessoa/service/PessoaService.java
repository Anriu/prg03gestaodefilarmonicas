package br.com.ifba.pessoa.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.instrumento.repository.InstrumentoRepository;
import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.pessoa.entity.Maestro;
import br.com.ifba.pessoa.entity.Monitor;
import br.com.ifba.pessoa.entity.MusicoBanda;
import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.pessoa.repository.PessoaRepository;
import br.com.ifba.usuario.service.UsuarioIService;
import java.time.Year;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de Pessoa.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class PessoaService extends GenericServiceImpl<Pessoa> implements PessoaIService {

    /** Sigla da filarmônica no meio da matrícula (ex.: 2026F25001). */
    private static final String SIGLA_MATRICULA = "F25";
    /** Fuso da banda: o servidor roda em UTC e o ano virado deve ser o da Bahia. */
    private static final ZoneId FUSO = ZoneId.of("America/Bahia");

    /** Acesso ao banco das pessoas. */
    private final PessoaRepository repository;
    /** Usado para buscar o instrumento do aluno pelo ID. */
    private final InstrumentoRepository instrumentoRepository;
    /** Ajusta o perfil de acesso quando o tipo da pessoa muda. */
    private final UsuarioIService usuarioService;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Pessoa, Long> getRepository() {
        return repository;
    }

    /** Resolve o instrumento e o monitor pelos IDs e salva a pessoa. */
    @Override
    @Transactional
    public Pessoa save(Pessoa pessoa, Long instrumentoId, Long monitorId) {
        vincular(pessoa, instrumentoId, monitorId);
        if (pessoa instanceof Aluno aluno) {
            aluno.setAnoEntrada(validarAno(aluno.getAnoEntrada()));
            aluno.setMatricula(gerarMatricula(aluno.getAnoEntrada()));
        }
        return save(pessoa);
    }

    /** Resolve o instrumento e o monitor pelos IDs e atualiza a pessoa. */
    @Override
    @Transactional
    public Pessoa update(Pessoa pessoa, Long instrumentoId, Long monitorId) {
        vincular(pessoa, instrumentoId, monitorId);
        return update(pessoa);
    }

    /**
     * Atualiza uma pessoa. O tipo pode mudar (ex.: aluno que entrou na banda vira músico,
     * músico vira monitor): a pessoa mantém o mesmo ID, o login, o instrumento e o histórico.
     * Se ela tiver login, o perfil acompanha o tipo novo.
     *
     * @throws BusinessException se a troca apagaria histórico (aulas, entregas ou apresentações).
     */
    @Override
    @Transactional
    public Pessoa update(Pessoa pessoa) {
        boolean trocouTipo = false;
        if (pessoa.getId() != null) {
            Pessoa atual = repository.findById(pessoa.getId()).orElse(null);
            if (atual != null) {
                manterMatricula(Hibernate.unproxy(atual), pessoa);
                Class<?> classeAtual = Hibernate.unproxy(atual).getClass();
                if (classeAtual != pessoa.getClass()) {
                    trocarTipo(pessoa.getId(), classeAtual, pessoa.getClass());
                    trocouTipo = true;
                }
            }
        }
        Pessoa salva = super.update(pessoa);
        if (trocouTipo) {
            usuarioService.sincronizarPerfil(salva);
        }
        return salva;
    }

    /**
     * Cria e apaga as linhas das tabelas de cada tipo. Todos os tipos herdam de {@link Aluno},
     * então {@code tb_pessoa} e {@code tb_aluno} nunca mudam; só as tabelas de músico,
     * monitor e maestro. Primeiro sai das tabelas que não valem mais (da mais específica
     * para a mais geral) e depois entra nas novas (da mais geral para a mais específica),
     * por causa das chaves estrangeiras entre elas.
     *
     * @param id          ID da pessoa.
     * @param classeAtual tipo salvo no banco.
     * @param classeNova  tipo enviado na atualização.
     */
    private void trocarTipo(Long id, Class<?> classeAtual, Class<?> classeNova) {
        if (ehMonitor(classeAtual) && !ehMonitor(classeNova)) {
            long aulas = repository.contarAulasDoMonitor(id);
            if (aulas > 0) {
                throw new BusinessException("Este monitor tem " + aulas
                        + " aula(s) registrada(s) e não pode deixar de ser monitor.");
            }
            // Os alunos que ele acompanhava ficam sem monitor até a coordenação escolher outro.
            repository.soltarAlunosDoMonitor(id);
            repository.removerMonitor(id);
        }
        if (ehMusico(classeAtual) && !ehMusico(classeNova)) {
            if (repository.contarHistoricoDoMusico(id) > 0) {
                throw new BusinessException("Esta pessoa tem entregas de material, de farda ou apresentações"
                        + " registradas como músico e não pode deixar de ser músico.");
            }
            repository.removerMusico(id);
        }
        if (ehMaestro(classeAtual) && !ehMaestro(classeNova)) {
            repository.removerMaestro(id);
        }

        if (!ehMusico(classeAtual) && ehMusico(classeNova)) {
            repository.inserirMusico(id);
        }
        if (!ehMonitor(classeAtual) && ehMonitor(classeNova)) {
            repository.inserirMonitor(id);
        }
        if (!ehMaestro(classeAtual) && ehMaestro(classeNova)) {
            repository.inserirMaestro(id);
        }
    }

    /** Gera matrícula para os cadastros antigos que estão sem. */
    @Override
    @Transactional
    public int gerarMatriculasFaltantes() {
        List<Aluno> semMatricula = repository.findSemMatricula();
        for (Aluno aluno : semMatricula) {
            if (aluno.getAnoEntrada() == null) {
                aluno.setAnoEntrada(anoAtual());
            }
            aluno.setMatricula(gerarMatricula(aluno.getAnoEntrada()));
            // Grava na hora para a próxima matrícula do mesmo ano enxergar esta.
            repository.saveAndFlush(aluno);
        }
        return semMatricula.size();
    }

    /**
     * Na edição, a matrícula e o ano de entrada continuam os que estão no banco,
     * mesmo que o corpo da requisição traga outros valores. Quem ainda não tinha
     * matrícula ganha uma agora.
     *
     * @param atual pessoa como está salva.
     * @param nova  pessoa recebida na atualização.
     */
    private void manterMatricula(Object atual, Pessoa nova) {
        if (!(nova instanceof Aluno alunoNovo) || !(atual instanceof Aluno alunoAtual)) {
            return;
        }
        if (alunoAtual.getMatricula() != null && !alunoAtual.getMatricula().isBlank()) {
            alunoNovo.setMatricula(alunoAtual.getMatricula());
            alunoNovo.setAnoEntrada(alunoAtual.getAnoEntrada());
            return;
        }
        Integer ano = alunoAtual.getAnoEntrada() != null ? alunoAtual.getAnoEntrada() : alunoNovo.getAnoEntrada();
        alunoNovo.setAnoEntrada(validarAno(ano));
        alunoNovo.setMatricula(gerarMatricula(alunoNovo.getAnoEntrada()));
    }

    /**
     * Monta a próxima matrícula do ano: ano + F25 + sequência de 3 dígitos (2026F25001).
     * A sequência recomeça a cada ano. É {@code synchronized} para dois cadastros ao
     * mesmo tempo não pegarem o mesmo número.
     *
     * @param ano ano de entrada.
     * @return matrícula livre.
     */
    private synchronized String gerarMatricula(int ano) {
        String prefixo = ano + SIGLA_MATRICULA;
        int maior = 0;
        for (String matricula : repository.findMatriculasComPrefixo(prefixo + "%")) {
            try {
                maior = Math.max(maior, Integer.parseInt(matricula.substring(prefixo.length())));
            } catch (NumberFormatException e) {
                // Matrícula antiga fora do padrão: não entra na conta.
            }
        }
        String proxima;
        do {
            maior++;
            proxima = prefixo + String.format("%03d", maior);
        } while (repository.existeMatricula(proxima));
        return proxima;
    }

    /**
     * @param ano ano informado pelo admin; {@code null} vira o ano atual.
     * @return o ano validado.
     * @throws BusinessException se o ano for depois do ano atual.
     */
    private static int validarAno(Integer ano) {
        int atual = anoAtual();
        if (ano == null) {
            return atual;
        }
        if (ano > atual) {
            throw new BusinessException("O ano de entrada não pode ser depois de " + atual + ".");
        }
        return ano;
    }

    /** @return o ano atual no fuso da banda. */
    private static int anoAtual() {
        return Year.now(FUSO).getValue();
    }

    /** @return {@code true} se o tipo tem linha em {@code tb_musico_banda} (músico ou monitor). */
    private static boolean ehMusico(Class<?> classe) {
        return MusicoBanda.class.isAssignableFrom(classe);
    }

    /** @return {@code true} se o tipo tem linha em {@code tb_monitor}. */
    private static boolean ehMonitor(Class<?> classe) {
        return Monitor.class.isAssignableFrom(classe);
    }

    /** @return {@code true} se o tipo tem linha em {@code tb_maestro}. */
    private static boolean ehMaestro(Class<?> classe) {
        return Maestro.class.isAssignableFrom(classe);
    }

    /**
     * Converte os IDs recebidos no DTO em entidades. Toda a hierarquia
     * (Musico, Monitor, Maestro) deriva de {@link Aluno}, então os vínculos valem para todos.
     *
     * @throws BusinessException se o monitor for a própria pessoa ou não for um Monitor.
     */
    private void vincular(Pessoa pessoa, Long instrumentoId, Long monitorId) {
        if (!(pessoa instanceof Aluno aluno)) {
            return;
        }
        aluno.setInstrumento(buscarRelacionado(instrumentoRepository, instrumentoId, "Instrumento"));

        if (monitorId == null) {
            aluno.setMonitor(null);
            return;
        }
        if (Objects.equals(monitorId, aluno.getId())) {
            throw new BusinessException("Uma pessoa não pode ser monitora de si mesma.");
        }
        Pessoa monitor = buscarRelacionado(repository, monitorId, "Monitor");
        if (!(Hibernate.unproxy(monitor) instanceof Monitor monitorEncontrado)) {
            throw new BusinessException("A pessoa com ID " + monitorId + " não é um monitor.");
        }
        aluno.setMonitor(monitorEncontrado);
    }
}
