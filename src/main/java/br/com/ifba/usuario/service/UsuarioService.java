package br.com.ifba.usuario.service;

import br.com.ifba.infrastructure.email.EmailIService;
import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.ForbiddenException;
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
import br.com.ifba.usuario.repository.PedidoCadastroRepository;
import br.com.ifba.usuario.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Value;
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
    /** Acesso aos pedidos de cadastro (para avisar no login que a conta aguarda aprovação). */
    private final PedidoCadastroRepository pedidoCadastroRepository;
    /** Usado para buscar a pessoa pelo ID. */
    private final PessoaRepository pessoaRepository;
    /** Criptografa e confere as senhas (BCrypt). */
    private final PasswordEncoder passwordEncoder;
    /** Gera o token JWT do login. */
    private final TokenIService tokenService;
    /** Envio de e-mails (link de recuperação de senha). */
    private final EmailIService emailService;

    /** Endereço do front, usado para montar o link do e-mail. */
    @Value("${app.front.url}")
    private String urlFront;

    /** Validade do código de recuperação, em minutos. */
    private static final int MINUTOS_RECUPERACAO = 30;
    /** Intervalo mínimo entre dois pedidos de recuperação da mesma conta, em minutos. */
    private static final int INTERVALO_PEDIDOS = 2;
    /** Gerador de números aleatórios seguro para os códigos. */
    private static final SecureRandom ALEATORIO = new SecureRandom();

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
        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            throw new BusinessException("A senha é obrigatória.");
        }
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

    /** Liga a pessoa, define o perfil, criptografa a nova senha (ou mantém a atual, se vier vazia) e atualiza. */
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
        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            usuario.setSenha(atual.getSenha());
        } else {
            usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        }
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
        if (encontrado.isEmpty() && pedidoCadastroRepository.findByLoginIgnoreCase(dados.getLogin())
                .map(p -> passwordEncoder.matches(dados.getSenha(), p.getSenha())).orElse(false)) {
            throw new ForbiddenException("Sua conta ainda está aguardando aprovação da coordenação.");
        }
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

    /** Troca o perfil do usuário quando o tipo da pessoa muda (ADMIN não é alterado). */
    @Override
    @Transactional
    public void sincronizarPerfil(Pessoa pessoa) {
        usuarioRepository.findByPessoaId(pessoa.getId()).ifPresent(usuario -> {
            Perfil novo = perfilDe(pessoa);
            if (usuario.getPerfil() == Perfil.ADMIN || usuario.getPerfil() == novo) {
                return;
            }
            usuario.setPerfil(novo);
            usuario.invalidarTokens();
            usuarioRepository.save(usuario);
        });
    }

    /**
     * Perfil correspondente ao tipo da pessoa. Monitor e Maestro são testados antes
     * de MusicoBanda e Aluno porque herdam deles. Também usado na aprovação de pedidos de cadastro.
     *
     * @param pessoa pessoa ligada ao usuário.
     * @return o perfil que combina com o tipo da pessoa.
     */
    static Perfil perfilDe(Pessoa pessoa) {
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

    /** Gera o código, guarda só o hash e manda o link; pedidos repetidos em sequência são ignorados. */
    @Override
    @Transactional
    public void solicitarRecuperacao(String login) {
        Optional<Usuario> encontrado = usuarioRepository.findByLoginIgnoreCase(login.trim());
        if (encontrado.isEmpty() || !Boolean.TRUE.equals(encontrado.get().getAtivo())) {
            return;
        }
        Usuario usuario = encontrado.get();
        LocalDateTime agora = LocalDateTime.now();
        if (usuario.getRecuperacaoPedida() != null
                && usuario.getRecuperacaoPedida().isAfter(agora.minusMinutes(INTERVALO_PEDIDOS))) {
            return;
        }
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        String codigo = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        usuario.setRecuperacaoHash(hash(codigo));
        usuario.setRecuperacaoExpira(agora.plusMinutes(MINUTOS_RECUPERACAO));
        usuario.setRecuperacaoPedida(agora);
        usuarioRepository.save(usuario);

        String link = urlFront.replaceAll("/$", "") + "/redefinir-senha?codigo=" + codigo;
        emailService.enviar(usuario.getLogin(), "Crie uma nova senha",
                "Olá!\n\nRecebemos um pedido para trocar a senha da sua conta na Filarmônica 25 de Fevereiro.\n\n"
                        + "Para criar a senha nova, abra este link (vale por " + MINUTOS_RECUPERACAO + " minutos):\n"
                        + link + "\n\nSe não foi você, ignore este e-mail. Sua senha continua a mesma.");
    }

    /** Confere o código, troca a senha, apaga o código e invalida os tokens antigos. */
    @Override
    @Transactional
    public void redefinirSenha(String token, String novaSenha) {
        Usuario usuario = usuarioRepository.findByRecuperacaoHash(hash(token.trim()))
                .orElseThrow(() -> new BusinessException("Link inválido ou já usado. Peça um novo."));
        if (usuario.getRecuperacaoExpira() == null || usuario.getRecuperacaoExpira().isBefore(LocalDateTime.now())) {
            usuario.limparRecuperacao();
            usuarioRepository.save(usuario);
            throw new BusinessException("O link venceu. Peça um novo.");
        }
        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuario.limparRecuperacao();
        usuario.invalidarTokens();
        usuarioRepository.save(usuario);
    }

    /**
     * Calcula o SHA-256 do código, em hexadecimal.
     *
     * @param codigo código de recuperação.
     * @return o hash em hexadecimal.
     */
    private static String hash(String codigo) {
        try {
            byte[] resumo = MessageDigest.getInstance("SHA-256").digest(codigo.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumo);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível.", e);
        }
    }
}
