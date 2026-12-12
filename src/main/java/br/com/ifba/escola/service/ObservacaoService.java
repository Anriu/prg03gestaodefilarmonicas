package br.com.ifba.escola.service;

import br.com.ifba.escola.entity.Observacao;
import br.com.ifba.escola.repository.ObservacaoRepository;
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
 * Classe que implementa as regras de negócio de Observacao.
 * O monitor só registra e consulta observações dos alunos que acompanha.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class ObservacaoService extends GenericServiceImpl<Observacao> implements ObservacaoIService {

    /** Acesso ao banco das observações. */
    private final ObservacaoRepository observacaoRepository;
    /** Regras de acesso da escola. */
    private final AcessoEscolaIService acessoEscola;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Observacao, Long> getRepository() {
        return observacaoRepository;
    }

    /** Confere o acesso ao aluno e lista as observações dele. */
    @Override
    public List<Observacao> findByAluno(Long alunoId) {
        Aluno aluno = acessoEscola.buscarAluno(alunoId);
        acessoEscola.conferirAcessoAoAluno(aluno);
        return observacaoRepository.findByAlunoIdOrderByDataDescIdDesc(alunoId);
    }

    /** Confere o acesso ao aluno, grava o usuário logado como autor e salva. */
    @Override
    @Transactional
    public Observacao save(Observacao observacao, Long alunoId) {
        preencher(observacao, alunoId);
        observacao.setAutor(acessoEscola.usuarioLogado());
        return save(observacao);
    }

    /** Só quem registrou (ou a administração) altera; o autor original é mantido. */
    @Override
    @Transactional
    public Observacao update(Observacao observacao, Long alunoId) {
        Observacao atual = findById(observacao.getId());
        conferirDono(atual);
        preencher(observacao, alunoId);
        observacao.setAutor(atual.getAutor());
        return update(observacao);
    }

    /** Só quem registrou (ou a administração) exclui. */
    @Override
    @Transactional
    public void delete(Observacao observacao) {
        conferirDono(observacao);
        super.delete(observacao);
    }

    /**
     * Liga o aluno (conferindo o acesso) e usa a data de hoje se nenhuma for informada.
     */
    private void preencher(Observacao observacao, Long alunoId) {
        Aluno aluno = acessoEscola.buscarAluno(alunoId);
        acessoEscola.conferirAcessoAoAluno(aluno);
        observacao.setAluno(aluno);
        if (observacao.getData() == null) {
            observacao.setData(LocalDate.now());
        }
    }

    /**
     * @throws ForbiddenException se o usuário logado não for quem registrou nem administrador.
     */
    private void conferirDono(Observacao observacao) {
        Usuario logado = acessoEscola.usuarioLogado();
        if (logado.getPerfil() != Perfil.ADMIN && !logado.getId().equals(observacao.getAutor().getId())) {
            throw new ForbiddenException("Só quem registrou a observação pode alterar ou excluir.");
        }
    }
}
