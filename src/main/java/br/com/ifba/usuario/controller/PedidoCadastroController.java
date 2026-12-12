package br.com.ifba.usuario.controller;

import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.usuario.dto.AprovarCadastroPutRequestDto;
import br.com.ifba.usuario.dto.PedidoCadastroGetResponseDto;
import br.com.ifba.usuario.dto.UsuarioGetResponseDto;
import br.com.ifba.usuario.service.PedidoCadastroIService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller dos pedidos de cadastro feitos pelo site.
 * O pedido em si é criado na rota pública {@code POST /auth/cadastro}; aqui o admin ou o maestro
 * lista, aprova ou recusa (ver {@code SecurityConfig}).
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/pedidoscadastro")
@RequiredArgsConstructor
public class PedidoCadastroController {

    /** Regras de negócio dos pedidos. */
    private final PedidoCadastroIService pedidoService;

    /** Converte entidades em DTOs. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista os pedidos aguardando aprovação.
     * Rota: GET http://localhost:8080/pedidoscadastro/findall (aceita ?page=0&size=10&sort=criadoEm,asc)
     * @param pageable página, quantidade e ordenação, lidos da URL.
     * @return {@link Page} de {@link PedidoCadastroGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PedidoCadastroGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(pedidoService.findAll(pageable).map(p -> objectMapperUtil.map(p, PedidoCadastroGetResponseDto.class)));
    }

    /**
     * Aprova o pedido, criando o usuário ligado à pessoa escolhida.
     * Rota: PUT http://localhost:8080/pedidoscadastro/aprovar/{id}
     * @param id ID do pedido.
     * @param dados pessoa que recebe o login.
     * @return o {@link UsuarioGetResponseDto} criado, com status 201 (Created).
     */
    @PutMapping(path = "/aprovar/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UsuarioGetResponseDto> aprovar(@PathVariable("id") Long id,
                                                         @Valid @RequestBody AprovarCadastroPutRequestDto dados) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(pedidoService.aprovar(id, dados.getPessoaId()), UsuarioGetResponseDto.class));
    }

    /**
     * Recusa (apaga) o pedido.
     * Rota: DELETE http://localhost:8080/pedidoscadastro/delete/{id}
     * @param id ID do pedido.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        pedidoService.delete(pedidoService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
