package br.com.ifba.escola.service;

import br.com.ifba.escola.dto.PresencaPostRequestDto;
import br.com.ifba.escola.entity.Aula;
import br.com.ifba.escola.entity.Presenca;
import br.com.ifba.escola.entity.SituacaoPresenca;
import br.com.ifba.escola.repository.AulaRepository;
import br.com.ifba.escola.repository.PresencaRepository;
import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.pessoa.entity.Monitor;
import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.pessoa.repository.PessoaRepository;
import br.com.ifba.usuario.entity.Perfil;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de Aula e da chamada.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class AulaService extends GenericServiceImpl<Aula> implements AulaIService {

    /** Acesso ao banco das aulas. */
    private final AulaRepository aulaRepository;
    /** Acesso ao banco da chamada. */
    private final PresencaRepository presencaRepository;
    /** Usado para buscar o monitor pelo ID. */
    private final PessoaRepository pessoaRepository;
    /** Regras de acesso da escola. */
    private final AcessoEscolaIService acessoEscola;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Aula, Long> getRepository() {
        return aulaRepository;
    }

    /** Busca a aula e confere se o usuário logado pode vê-la. */
    @Override
    public Aula abrir(Long id) {
        Aula aula = findById(id);
        acessoEscola.conferirAcessoAAula(aula);
        return aula;
    }

    /** Lista as aulas do monitor logado. */
    @Override
    public List<Aula> minhas() {
        return aulaRepository.findByMonitorIdOrderByDataDescHorarioInicioDesc(acessoEscola.monitorLogado().getId());
    }

    /** Lista as aulas do monitor de hoje em diante. */
    @Override
    public List<Aula> proximasDoMonitor(Long monitorId) {
        return aulaRepository.findByMonitorIdAndDataGreaterThanEqualOrderByDataAscHorarioInicioAsc(monitorId, LocalDate.now());
    }

    /** Define o monitor da aula, confere o horário e salva. */
    @Override
    @Transactional
    public Aula save(Aula aula, Long monitorId) {
        aula.setMonitor(acessoEscola.usuarioLogado().getPerfil() == Perfil.MONITOR
                ? acessoEscola.monitorLogado()
                : buscarMonitor(monitorId));
        conferirHorario(aula);
        return save(aula);
    }

    /** Confere o acesso à aula atual, mantém o monitor (ou troca, se for a administração) e atualiza. */
    @Override
    @Transactional
    public Aula update(Aula aula, Long monitorId) {
        Aula atual = abrir(aula.getId());
        boolean administracaoTrocandoMonitor = monitorId != null
                && acessoEscola.usuarioLogado().getPerfil() == Perfil.ADMIN;
        aula.setMonitor(administracaoTrocandoMonitor ? buscarMonitor(monitorId) : atual.getMonitor());
        conferirHorario(aula);
        return update(aula);
    }

    /** Confere o acesso, apaga a chamada da aula e depois a aula. */
    @Override
    @Transactional
    public void delete(Aula aula) {
        acessoEscola.conferirAcessoAAula(aula);
        presencaRepository.deleteByAulaId(aula.getId());
        super.delete(aula);
    }

    /** Confere o acesso à aula e devolve a chamada em ordem de nome. */
    @Override
    public List<Presenca> chamada(Long aulaId) {
        abrir(aulaId);
        return presencaRepository.findByAulaIdOrderByAlunoNomeAsc(aulaId);
    }

    /**
     * Para cada aluno enviado: confere se é da turma do monitor da aula e grava a situação,
     * criando o registro ou substituindo o que já existia.
     */
    @Override
    @Transactional
    public List<Presenca> registrarChamada(Long aulaId, List<PresencaPostRequestDto> presencas) {
        Aula aula = abrir(aulaId);
        Set<Long> jaInformados = new HashSet<>();
        for (PresencaPostRequestDto item : presencas) {
            if (!jaInformados.add(item.getAlunoId())) {
                throw new BusinessException("O aluno com ID " + item.getAlunoId() + " apareceu mais de uma vez na chamada.");
            }
            Aluno aluno = acessoEscola.buscarAluno(item.getAlunoId());
            if (aluno.getMonitor() == null || !aluno.getMonitor().getId().equals(aula.getMonitor().getId())) {
                throw new BusinessException("O aluno " + aluno.getNome() + " não é da turma deste monitor.");
            }
            Presenca presenca = presencaRepository.findByAulaIdAndAlunoId(aulaId, aluno.getId()).orElseGet(Presenca::new);
            presenca.setAula(aula);
            presenca.setAluno(aluno);
            presenca.setSituacao(item.getSituacao());
            presenca.setJustificativa(item.getSituacao() == SituacaoPresenca.PRESENTE ? null : item.getJustificativa());
            presencaRepository.save(presenca);
        }
        return presencaRepository.findByAulaIdOrderByAlunoNomeAsc(aulaId);
    }

    /**
     * @param monitorId ID informado pela administração.
     * @return o monitor.
     * @throws BusinessException se o ID faltar ou não for de um monitor.
     */
    private Monitor buscarMonitor(Long monitorId) {
        if (monitorId == null) {
            throw new BusinessException("Informe o monitor da aula (monitorId).");
        }
        Pessoa pessoa = buscarRelacionado(pessoaRepository, monitorId, "Monitor");
        if (!(Hibernate.unproxy(pessoa) instanceof Monitor monitor)) {
            throw new BusinessException("A pessoa com ID " + monitorId + " não é monitor.");
        }
        return monitor;
    }

    /** O término, quando informado, precisa ser depois do início. */
    private void conferirHorario(Aula aula) {
        if (aula.getHorarioInicio() != null && aula.getHorarioFim() != null
                && !aula.getHorarioFim().isAfter(aula.getHorarioInicio())) {
            throw new BusinessException("O horário de término precisa ser depois do horário de início.");
        }
    }
}
