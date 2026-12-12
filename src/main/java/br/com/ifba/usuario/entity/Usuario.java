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

    /**
     * Versão dos tokens do usuário. Sobe sempre que a senha, o perfil ou a situação mudam,
     * e todo token emitido antes disso deixa de valer (ver {@code TokenAtivoValidator}).
     * A coluna aceita nulo para não quebrar os usuários que já existiam no banco.
     */
    @Column(name = "versao_token")
    private Integer versaoToken = 0;

    /**
     * Hash (SHA-256) do código de recuperação de senha enviado por e-mail.
     * O código em si nunca fica no banco; vale uma vez só.
     */
    @Column(name = "recuperacao_hash", length = 64)
    private String recuperacaoHash;

    /** Até quando o código de recuperação vale. */
    @Column(name = "recuperacao_expira")
    private java.time.LocalDateTime recuperacaoExpira;

    /** Quando o último código foi pedido (evita mandar vários e-mails seguidos). */
    @Column(name = "recuperacao_pedida")
    private java.time.LocalDateTime recuperacaoPedida;

    /**
     * @return a versão atual dos tokens, tratando o nulo dos registros antigos como 0.
     */
    public int versaoAtualDoToken() {
        return versaoToken == null ? 0 : versaoToken;
    }

    /** Faz todos os tokens já emitidos para este usuário deixarem de valer. */
    public void invalidarTokens() {
        versaoToken = versaoAtualDoToken() + 1;
    }

    /** Apaga o código de recuperação (depois de usado ou vencido). */
    public void limparRecuperacao() {
        recuperacaoHash = null;
        recuperacaoExpira = null;
    }
}
