package br.com.ifba.usuario.repository;

import br.com.ifba.usuario.entity.Perfil;
import br.com.ifba.usuario.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository responsável pelas operações de CRUD de Usuario.
 *
 * @author anriu
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * @param login e-mail de login (ignora maiúsculas/minúsculas).
     * @return o usuário, se existir.
     */
    Optional<Usuario> findByLoginIgnoreCase(String login);

    /**
     * @param login e-mail de login.
     * @return {@code true} se já existe usuário com esse login.
     */
    boolean existsByLoginIgnoreCase(String login);

    /**
     * @param perfil perfil de acesso.
     * @return {@code true} se existe ao menos um usuário com o perfil.
     */
    boolean existsByPerfil(Perfil perfil);

    /**
     * @param perfil perfil de acesso.
     * @return quantos usuários têm o perfil.
     */
    long countByPerfil(Perfil perfil);

    /**
     * @param recuperacaoHash hash do código de recuperação.
     * @return o usuário dono do código, se existir.
     */
    Optional<Usuario> findByRecuperacaoHash(String recuperacaoHash);

    /**
     * @param pessoaId ID da pessoa.
     * @return {@code true} se a pessoa já tiver login.
     */
    boolean existsByPessoaId(Long pessoaId);

    /**
     * @param pessoaId ID da pessoa.
     * @return o usuário ligado à pessoa, se ela tiver login.
     */
    Optional<Usuario> findByPessoaId(Long pessoaId);
}
