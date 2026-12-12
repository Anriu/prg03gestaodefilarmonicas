package br.com.ifba.usuario.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Pedido de cadastro feito pela própria pessoa no site.
 * Fica aguardando até o admin ou o maestro aprovar, ligando o pedido a uma pessoa cadastrada
 * (o perfil vem do tipo dela). Ao aprovar, vira um {@link Usuario} e o pedido é apagado.
 *
 * @author anriu
 */
@Entity
@Table(name = "pedidos_cadastro")
@Getter
@Setter
@NoArgsConstructor
public class PedidoCadastro extends PersistenceEntity {

    /** Nome informado pela pessoa. */
    @Column(name = "nome", nullable = false)
    private String nome;

    /** E-mail que será o login. */
    @Column(name = "login", nullable = false, unique = true)
    private String login;

    /** Senha já criptografada com BCrypt; passa direto para o usuário na aprovação. */
    @Column(name = "senha", nullable = false)
    private String senha;

    /** Quando o pedido foi feito. */
    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;
}
