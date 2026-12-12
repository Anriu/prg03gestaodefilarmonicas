package br.com.ifba.usuario.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.pessoa.repository.PessoaRepository;
import br.com.ifba.usuario.entity.PedidoCadastro;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.repository.PedidoCadastroRepository;
import br.com.ifba.usuario.repository.UsuarioRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de PedidoCadastro.
 * A aprovação reaproveita o {@link UsuarioIService}, então valem as mesmas regras
 * de perfil (vem do tipo da pessoa) e de pessoa com um único login.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class PedidoCadastroService extends GenericServiceImpl<PedidoCadastro> implements PedidoCadastroIService {

    /** Acesso ao banco dos pedidos. */
    private final PedidoCadastroRepository pedidoRepository;
    /** Acesso ao banco dos usuários (para não repetir e-mail). */
    private final UsuarioRepository usuarioRepository;
    /** Acesso ao banco das pessoas. */
    private final PessoaRepository pessoaRepository;
    /** Criptografia de senha (BCrypt). */
    private final PasswordEncoder passwordEncoder;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<PedidoCadastro, Long> getRepository() {
        return pedidoRepository;
    }

    /** Confere se o e-mail está livre, criptografa a senha e salva o pedido. */
    @Override
    @Transactional
    public PedidoCadastro solicitar(String nome, String login, String senha) {
        String email = login.trim();
        if (usuarioRepository.existsByLoginIgnoreCase(email) || pedidoRepository.existsByLoginIgnoreCase(email)) {
            throw new BusinessException("Já existe uma conta ou um pedido com este e-mail.");
        }
        PedidoCadastro pedido = new PedidoCadastro();
        pedido.setNome(nome.trim());
        pedido.setLogin(email);
        pedido.setSenha(passwordEncoder.encode(senha));
        pedido.setCriadoEm(LocalDateTime.now());
        return save(pedido);
    }

    /** Cria o usuário com a senha do pedido, ligado à pessoa escolhida, e apaga o pedido. */
    @Override
    @Transactional
    public Usuario aprovar(Long id, Long pessoaId) {
        PedidoCadastro pedido = findById(id);
        if (usuarioRepository.existsByLoginIgnoreCase(pedido.getLogin())) {
            throw new BusinessException("Já existe um usuário com o login " + pedido.getLogin() + ".");
        }
        if (usuarioRepository.existsByPessoaId(pessoaId)) {
            throw new BusinessException("Esta pessoa já tem login. Escolha outra.");
        }
        Usuario usuario = new Usuario();
        usuario.setLogin(pedido.getLogin());
        usuario.setSenha(pedido.getSenha());
        usuario.setAtivo(true);
        usuario.setPessoa(pessoaRepository.findById(pessoaId)
                .orElseThrow(() -> new BusinessException("Pessoa não encontrada.")));
        usuario.setPerfil(UsuarioService.perfilDe(usuario.getPessoa()));
        Usuario salvo = usuarioRepository.save(usuario);
        delete(pedido);
        return salvo;
    }

    /** Usa BCrypt para comparar a senha com a do pedido. */
    @Override
    public boolean aguardandoAprovacao(String login, String senha) {
        return pedidoRepository.findByLoginIgnoreCase(login.trim())
                .map(p -> passwordEncoder.matches(senha, p.getSenha()))
                .orElse(false);
    }
}
