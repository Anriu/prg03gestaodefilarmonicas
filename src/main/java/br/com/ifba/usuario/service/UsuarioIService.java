package br.com.ifba.usuario.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.UnauthorizedException;
import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.usuario.dto.LoginPostRequestDto;
import br.com.ifba.usuario.dto.SenhaPutRequestDto;
import br.com.ifba.usuario.dto.TokenGetResponseDto;
import br.com.ifba.usuario.entity.Usuario;

/**
 * Interface de contrato para as regras de negócio de Usuario e do login.
 *
 * @author anriu
 */
public interface UsuarioIService extends GenericService<Usuario> {

    /**
     * Salva um usuário, ligando a pessoa pelo ID e criptografando a senha.
     *
     * @param usuario  usuário a salvar.
     * @param pessoaId ID da pessoa; {@code null} para administrador.
     * @return usuário salvo.
     * @throws BusinessException se o login já existir ou o perfil não combinar com a pessoa.
     */
    Usuario save(Usuario usuario, Long pessoaId);

    /**
     * Atualiza um usuário, ligando a pessoa pelo ID e criptografando a nova senha.
     *
     * @param usuario  usuário com o ID preenchido.
     * @param pessoaId ID da pessoa; {@code null} para administrador.
     * @return usuário atualizado.
     */
    Usuario update(Usuario usuario, Long pessoaId);

    /**
     * Confere login e senha e gera o token de acesso.
     *
     * @param dados login e senha.
     * @return o token e os dados básicos do usuário.
     * @throws UnauthorizedException se o login ou a senha estiverem errados, ou o usuário estiver inativo.
     */
    TokenGetResponseDto login(LoginPostRequestDto dados);

    /**
     * Busca o usuário dono do token da requisição atual.
     *
     * @return o usuário logado.
     * @throws UnauthorizedException se não houver usuário logado.
     */
    Usuario buscarLogado();

    /**
     * Troca a senha do usuário logado. Os tokens emitidos antes deixam de valer.
     *
     * @param dados senha atual e nova senha.
     * @return um token novo, para o usuário continuar conectado.
     * @throws BusinessException se a senha atual estiver errada.
     */
    TokenGetResponseDto alterarSenha(SenhaPutRequestDto dados);

    /**
     * Cria um administrador se ainda não existir nenhum.
     *
     * @param login e-mail do administrador.
     * @param senha senha inicial.
     * @return {@code true} se o administrador foi criado agora.
     */
    boolean criarAdminInicial(String login, String senha);

    /**
     * Gera um código de recuperação e manda o link por e-mail, se o login existir e estiver ativo.
     * Não diz se o e-mail existe, para ninguém descobrir quais contas há no sistema.
     *
     * @param login e-mail da conta.
     */
    void solicitarRecuperacao(String login);

    /**
     * Troca a senha usando o código recebido por e-mail e derruba as sessões abertas.
     *
     * @param token código do link.
     * @param novaSenha senha nova.
     * @throws br.com.ifba.infrastructure.exception.BusinessException se o código for inválido ou estiver vencido.
     */
    void redefinirSenha(String token, String novaSenha);

    /**
     * Ajusta o perfil do usuário da pessoa depois que o tipo dela mudou
     * (ex.: aluno que virou músico passa de ALUNO para MUSICO). Quem tem perfil ADMIN
     * continua ADMIN. Se o perfil mudar, os tokens antigos deixam de valer e a pessoa
     * precisa entrar de novo para ver o menu novo.
     *
     * @param pessoa pessoa já salva com o tipo novo.
     */
    void sincronizarPerfil(Pessoa pessoa);
}
