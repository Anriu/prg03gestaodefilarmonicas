package br.com.ifba.usuario.repository;

import br.com.ifba.usuario.entity.PedidoCadastro;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository responsável pelas operações de CRUD de PedidoCadastro.
 *
 * @author anriu
 */
@Repository
public interface PedidoCadastroRepository extends JpaRepository<PedidoCadastro, Long> {

    /**
     * @param login e-mail do pedido.
     * @return o pedido com esse e-mail, se existir.
     */
    Optional<PedidoCadastro> findByLoginIgnoreCase(String login);

    /**
     * @param login e-mail do pedido.
     * @return {@code true} se já houver pedido com esse e-mail.
     */
    boolean existsByLoginIgnoreCase(String login);
}
