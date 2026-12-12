package br.com.ifba.usuario.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.UnauthorizedException;
import br.com.ifba.infrastructure.security.TokenIService;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.pessoa.entity.Maestro;
import br.com.ifba.pessoa.entity.Monitor;
import br.com.ifba.pessoa.entity.MusicoBanda;
import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.pessoa.repository.PessoaRepository;
import br.com.ifba.usuario.dto.LoginPostRequestDto;
import br.com.ifba.usuario.dto.SenhaPutRequestDto;
import br.com.ifba.usuario.dto.TokenGetResponseDto;
import br.com.ifba.usuario.entity.Perfil;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.repository.UsuarioRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de Usuario e do login.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class UsuarioService extends GenericServiceImpl<Usuario> implements UsuarioIService {

    /** Acesso ao banco dos usuários. */
    private final UsuarioRepository usuarioRepository;
    /** Usado para buscar a pessoa pelo ID. */
    private final PessoaRepository pessoaRepository;
    /** Criptografa e confere as senhas (BCrypt). */
    private final PasswordEncoder passwordEncoder;
    /** Gera o token JWT do login. */
    private final TokenIService tokenService;

    /**
     * Hash de uma senha qualquer, usado quando o login não existe. Assim o BCrypt roda
     * do mesmo jeito nos dois casos e o tempo de resposta não revela quais logins existem.
     */
    private String hashParaLoginInexistente;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Usuario, Long> getRepository() {
        return usuarioRepository;
    }

    /** Liga a pessoa, define o perfil, criptografa a senha e salva. */
    @Override
    @Transactional
    public Usuario save(Usuario usuario, Long pessoaId) {
        if (usuarioRepository.existsByLoginIgnoreCase(usuario.getLogin())) {
            throw new BusinessException("Já existe um usuário com o login " + usuario.getLogin() + ".");
        }
        vincular(usuario, pessoaId);
        if (usuario.getAtivo() == null) {
            usuario.setAtivo(true);
        }
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        return save(usuario);
    }

    /** Liga a pessoa, define o perfil, criptografa a nova senha e atualiza. */
    @Override
    @Transactional
    public Usuario update(Usuario usuario, Long pessoaId) {
        Usuario atual = findById(usuario.getId());
        if (!atual.getLogin().equalsIgnoreCase(usuario.getLogin())
                && usuarioRepository.existsByLoginIgnoreCase(usuario.getLogin())) {
            throw new BusinessException("Já existe um usuário com o login " + usuario.getLogin() + ".");
        }
        if (atual.getPerfil() == Perfil.ADMIN && usuario.getPerfil() != Perfil.ADMIN) {
            impedirRemoverUltimoAdmin();
        }
        vincular(usuario, pessoaId);
        if (usuario.getAtivo() == null) {
            usuario.setAtivo(atual.getAtivo());
        }
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        // A atualização pode trocar senha, perfil ou situação: os tokens antigos deixam de valer.
        usuario.setVersaoToken(atual.versaoAtualDoToken() + 1);
        return update(usuario);
    }

    /** Exclui o usuário, sem deixar o sistema sem nenhum administrador. */
    @Override
    @Transactional
    public void delete(Usuario usuario) {
        if (usuario.getPerfil() == Perfil.ADMIN) {
            impedirRemoverUltimoAdmin();
        }
        super.delete(usuario);
    }

    /**
     * Confere login e senha e devolve o token.
     * A senha é sempre conferida, mesmo quando o login não existe, e a mensagem de erro é
     * a mesma para login errado, senha errada e usuário inativo.
     */
    @Override
    public TokenGetResponseDto login(LoginPostRequestDto dados) {
        Optional<Usuario> encontrado = usuarioRepository.findByLoginIgnoreCase(dados.getLogin());
        String hash = encontrado.map(Usuario::getSenha).orElseGet(this::hashParaLoginInexistente);
        boolean senhaConfere = passwordEncoder.matches(dados.getSenha(), hash);
        Usuario usuario = encontrado
                .filter(u -> senhaConfere && Boolean.TRUE.equals(u.getAtivo()))
                .orElseThrow(() -> new UnauthorizedException("Login ou senha inválidos."));
        return montarToken(usuario);
    }

    /** Lê o login do token da requisição e busca o usuário. */
    @Override
    public Usuario buscarLogado() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao == null || !autenticacao.isAuthenticated()) {
            throw new UnauthorizedException("Nenhum usuário logado.");
        }
        return usuarioRepository.findByLoginIgnoreCase(autenticacao.getName())
                .orElseThrow(() -> new UnauthorizedException("Usuário do token não existe mais."));
    }

    /**
     * Confere a senha atual, grava a nova e invalida os tokens antigos.
     * Devolve um token novo para o usuário continuar conectado no aparelho em que trocou a senha.
     */
    @Override
    @Transactional
    public TokenGetResponseDto alterarSenha(SenhaPutRequestDto dados) {
        Usuario usuario = buscarLogado();
        if (!passwordEncoder.matches(dados.getSenhaAtual(), usuario.getSenha())) {
            throw new BusinessException("A senha atual está incorreta.");
        }
        usuario.setSenha(passwordEncoder.encode(dados.getNovaSenha()));
        usuario.invalidarTokens();
        return montarToken(usuario);
    }

    /** Cria o primeiro administrador, se ainda não existir nenhum. */
    @Override
    @Transactional
    public boolean criarAdminInicial(String login, String senha) {
        if (usuarioRepository.existsByPerfil(Perfil.ADMIN)) {
            return false;
        }
        Usuario admin = new Usuario();
        admin.setLogin(login);
        admin.setSenha(passwordEncoder.encode(senha));
        admin.setPerfil(Perfil.ADMIN);
        admin.setAtivo(true);
        save(admin);
        return true;
    }

    /**
     * Liga a pessoa ao usuário e confere o perfil.
     * Com pessoa, o perfil vem do tipo dela (o maestro também pode receber ADMIN).
     * Sem pessoa, só o perfil ADMIN é aceito.
     *
     * @param usuario  usuário a preencher.
     * @param pessoaId ID da pessoa; {@code null} para administrador.
     */
    private void vincular(Usuario usuario, Long pessoaId) {
        if (pessoaId == null) {
            if (usuario.getPerfil() != Perfil.ADMIN) {
                throw new BusinessException("Usuário sem pessoa (pessoaId) só pode ter o perfil ADMIN.");
            }
            usuario.setPessoa(null);
            return;
        }
        Pessoa pessoa = buscarRelacionado(pessoaRepository, pessoaId, "Pessoa");
        Perfil perfilDaPessoa = perfilDe(pessoa);
        if (usuario.getPerfil() != null && usuario.getPerfil() != perfilDaPessoa && usuario.getPerfil() != Perfil.ADMIN) {
            throw new BusinessException("O perfil " + usuario.getPerfil() + " não combina com a pessoa, que é "
                    + pessoa.getTipo() + " (perfil " + perfilDaPessoa + ").");
        }
        if (usuario.getPerfil() == null) {
            usuario.setPerfil(perfilDaPessoa);
        }
        usuario.setPessoa(pessoa);
    }

    /**
     * Perfil correspondente ao tipo da pessoa. Monitor e Maestro são testados antes
     * de MusicoBanda e Aluno porque herdam deles.
     */
    private Perfil perfilDe(Pessoa pessoa) {
        Object real = Hibernate.unproxy(pessoa);
        if (real instanceof Maestro) {
            return Perfil.MAESTRO;
        }
        if (real instanceof Monitor) {
            return Perfil.MONITOR;
        }
        if (real instanceof MusicoBanda) {
            return Perfil.MUSICO;
        }
        if (real instanceof Aluno) {
            return Perfil.ALUNO;
        }
        throw new BusinessException("Tipo de pessoa sem perfil de acesso: " + pessoa.getTipo() + ".");
    }

    /**
     * Gera o token do usuário e monta a resposta do login.
     *
     * @param usuario usuário autenticado.
     * @return token, validade e dados básicos do usuário.
     */
    private TokenGetResponseDto montarToken(Usuario usuario) {
        Jwt token = tokenService.gerarToken(usuario);
        return new TokenGetResponseDto(token.getTokenValue(), "Bearer", token.getExpiresAt(),
                usuario.getId(), usuario.getPerfil(),
                usuario.getPessoa() == null ? null : usuario.getPessoa().getId());
    }

    /** @return o hash usado quando o login não existe (gerado uma vez só). */
    private String hashParaLoginInexistente() {
        if (hashParaLoginInexistente == null) {
            hashParaLoginInexistente = passwordEncoder.encode("login-inexistente");
        }
        return hashParaLoginInexistente;
    }

    /** Impede que o último administrador seja removido ou rebaixado. */
    private void impedirRemoverUltimoAdmin() {
        if (usuarioRepository.countByPerfil(Perfil.ADMIN) <= 1) {
            throw new BusinessException("Este é o único administrador. Cadastre outro antes de removê-lo.");
        }
    }
}
