package br.com.ifba.escola.service;

import br.com.ifba.escola.entity.Aula;
import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.ForbiddenException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.pessoa.entity.Monitor;
import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.pessoa.repository.PessoaRepository;
import br.com.ifba.usuario.entity.Perfil;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.service.UsuarioIService;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementa as regras de acesso da escola.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AcessoEscolaService implements AcessoEscolaIService {

    /** Dá o usuário logado. */
    private final UsuarioIService usuarioService;
    /** Usado para buscar o aluno pelo ID. */
    private final PessoaRepository pessoaRepository;

    /** Busca o usuário dono do token da requisição. */
    @Override
    public Usuario usuarioLogado() {
        return usuarioService.buscarLogado();
    }

    /** Devolve o monitor logado ou recusa com 403 se o perfil não for MONITOR. */
    @Override
    public Monitor monitorLogado() {
        Usuario usuario = usuarioLogado();
        if (usuario.getPerfil() != Perfil.MONITOR
                || !(Hibernate.unproxy(usuario.getPessoa()) instanceof Monitor monitor)) {
            throw new ForbiddenException("Esta ação é só para monitores.");
        }
        return monitor;
    }

    /** Busca a pessoa pelo ID e confere se ela é aluno. */
    @Override
    public Aluno buscarAluno(Long alunoId) {
        if (alunoId == null) {
            throw new BusinessException("Informe o aluno (alunoId).");
        }
        Pessoa pessoa = pessoaRepository.findById(alunoId)
                .orElseThrow(() -> new NotFoundException("Aluno com ID " + alunoId + " não encontrado(a)."));
        if (!(Hibernate.unproxy(pessoa) instanceof Aluno aluno)) {
            throw new BusinessException("A pessoa com ID " + alunoId + " não é aluno.");
        }
        return aluno;
    }

    /** Libera administração e maestro; o monitor só passa se acompanhar o aluno. */
    @Override
    public void conferirAcessoAoAluno(Aluno aluno) {
        Usuario usuario = usuarioLogado();
        switch (usuario.getPerfil()) {
            case ADMIN, MAESTRO -> { }
            case MONITOR -> {
                Long monitorId = usuario.getPessoa().getId();
                if (aluno.getMonitor() == null || !monitorId.equals(aluno.getMonitor().getId())) {
                    throw new ForbiddenException("Este aluno não é acompanhado por você.");
                }
            }
            default -> throw new ForbiddenException("Seu perfil não tem acesso aos dados deste aluno.");
        }
    }

    /** Libera administração e maestro; o monitor só passa se a aula for dele. */
    @Override
    public void conferirAcessoAAula(Aula aula) {
        Usuario usuario = usuarioLogado();
        switch (usuario.getPerfil()) {
            case ADMIN, MAESTRO -> { }
            case MONITOR -> {
                if (!usuario.getPessoa().getId().equals(aula.getMonitor().getId())) {
                    throw new ForbiddenException("Esta aula é de outro monitor.");
                }
            }
            default -> throw new ForbiddenException("Seu perfil não tem acesso a esta aula.");
        }
    }
}
