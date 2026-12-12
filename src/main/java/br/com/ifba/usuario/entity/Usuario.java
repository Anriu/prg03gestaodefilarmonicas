package br.com.ifba.usuario.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.pessoa.entity.Pessoa;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Conta de acesso ao sistema. Fica separada de {@link Pessoa} porque nem toda pessoa
 * precisa entrar no sistema e o administrador não precisa ser uma pessoa cadastrada.
 *
 * @author anriu
 */
@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
public class Usuario extends PersistenceEntity {

    /** E-mail usado para entrar; único no sistema. */
    @Column(name = "login", nullable = false, unique = true)
    private String login;

    /** Senha criptografada com BCrypt; a senha original nunca é guardada. */
    @Column(name = "senha", nullable = false)
    private String senha;

    /** Perfil de acesso. */
    @Enumerated(EnumType.STRING)
    @Column(name = "perfil", nullable = false)
    private Perfil perfil;

    /** Se o usuário pode entrar no sistema. */
    @Column(name = "ativo", nullable = false)
    private Boolean ativo = true;

    /** Pessoa ligada ao usuário; {@code null} para administrador. Cada pessoa tem no máximo um usuário. */
    @OneToOne
    @JoinColumn(name = "pessoa_id", unique = true)
    private Pessoa pessoa;
}
