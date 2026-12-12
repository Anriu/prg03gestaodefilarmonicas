package br.com.ifba.escola.service;

import br.com.ifba.escola.entity.Diagnostico;
import br.com.ifba.escola.repository.DiagnosticoRepository;
import br.com.ifba.infrastructure.exception.ForbiddenException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.usuario.entity.Perfil;
import br.com.ifba.usuario.entity.Usuario;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de Diagnostico.
 * O monitor só registra e consulta diagnósticos dos alunos que acompanha.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class DiagnosticoService extends GenericServiceImpl<Diagnostico> implements DiagnosticoIService {

    /** Acesso ao banco dos diagnósticos. */
    private final DiagnosticoRepository diagnosticoRepository;
    /** Regras de acesso da escola. */
    private final AcessoEscolaIService acessoEscola;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Diagnostico, Long> getRepository() {
        return diagnosticoRepository;
    }

    /** Confere o acesso ao aluno e lista os diagnósticos dele. */
    @Override
    public List<Diagnostico> findByAluno(Long alunoId) {
        Aluno aluno = acessoEscola.buscarAluno(alunoId);
        acessoEscola.conferirAcessoAoAluno(aluno);
        return diagnosticoRepository.findByAlunoIdOrderByDataDescIdDesc(alunoId);
    }

    /** Lista os alunos indicados como prontos (rota liberada só para administração e maestro). */
    @Override
    public List<Diagnostico> listarProntosParaBanda() {
        return diagnosticoRepository.findByProntoParaBandaTrueOrderByDataDesc();
    }

    /** Confere o acesso ao aluno, grava o usuário logado como avaliador e salva. */
    @Override
    @Transactional
    public Diagnostico save(Diagnostico diagnostico, Long alunoId) {
        preencher(diagnostico, alunoId);
        diagnostico.setAvaliador(acessoEscola.usuarioLogado());
        return save(diagnostico);
    }

    /** Só quem registrou (ou a administração) altera; o avaliador original é mantido. */
    @Override
    @Transactional
    public Diagnostico update(Diagnostico diagnostico, Long alunoId) {
        Diagnostico atual = findById(diagnostico.getId());
        conferirDono(atual);
        preencher(diagnostico, alunoId);
        diagnostico.setAvaliador(atual.getAvaliador());
        return update(diagnostico);
    }

    /** Só quem registrou (ou a administração) exclui. */
    @Override
    @Transactional
    public void delete(Diagnostico diagnostico) {
        conferirDono(diagnostico);
        super.delete(diagnostico);
    }

    /**
     * Liga o aluno (conferindo o acesso) e usa a data de hoje se nenhuma for informada.
     */
    private void preencher(Diagnostico diagnostico, Long alunoId) {
        Aluno aluno = acessoEscola.buscarAluno(alunoId);
        acessoEscola.conferirAcessoAoAluno(aluno);
        diagnostico.setAluno(aluno);
        if (diagnostico.getData() == null) {
            diagnostico.setData(LocalDate.now());
        }
        if (diagnostico.getProntoParaBanda() == null) {
            diagnostico.setProntoParaBanda(false);
        }
    }

    /**
     * @throws ForbiddenException se o usuário logado não for quem registrou nem administrador.
     */
    private void conferirDono(Diagnostico diagnostico) {
        Usuario logado = acessoEscola.usuarioLogado();
        if (logado.getPerfil() != Perfil.ADMIN && !logado.getId().equals(diagnostico.getAvaliador().getId())) {
            throw new ForbiddenException("Só quem registrou o diagnóstico pode alterar ou excluir.");
        }
    }
}
