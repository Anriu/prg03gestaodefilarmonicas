package br.com.ifba.usuario.service;

import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.usuario.entity.PedidoCadastro;
import br.com.ifba.usuario.entity.Usuario;

/**
 * Interface de contrato para as regras de negócio de PedidoCadastro.
 *
 * @author anriu
 */
public interface PedidoCadastroIService extends GenericService<PedidoCadastro> {

    /**
     * Registra um pedido de conta feito pelo site.
     *
     * @param nome nome informado.
     * @param login e-mail informado.
     * @param senha senha escolhida (é criptografada antes de salvar).
     * @return o pedido salvo.
     * @throws br.com.ifba.infrastructure.exception.BusinessException se o e-mail já tiver conta ou pedido.
     */
    PedidoCadastro solicitar(String nome, String login, String senha);

    /**
     * Aprova o pedido: cria o usuário ligado à pessoa e apaga o pedido.
     *
     * @param id ID do pedido.
     * @param pessoaId pessoa que recebe o login.
     * @return o usuário criado.
     */
    Usuario aprovar(Long id, Long pessoaId);

    /**
     * Confere se há um pedido aguardando com esse login e essa senha (para avisar no login).
     *
     * @param login e-mail.
     * @param senha senha digitada.
     * @return {@code true} se o pedido existir e a senha conferir.
     */
    boolean aguardandoAprovacao(String login, String senha);
}
