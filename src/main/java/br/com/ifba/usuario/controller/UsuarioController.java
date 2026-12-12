package br.com.ifba.usuario.controller;

import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.usuario.dto.UsuarioGetResponseDto;
import br.com.ifba.usuario.dto.UsuarioPostRequestDto;
import br.com.ifba.usuario.dto.UsuarioPutRequestDto;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.service.UsuarioIService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por intermediar as requisições REST
 * com as regras de negócio do Service de Usuario.
 *
 * <p>Recebe e devolve apenas DTOs: a entidade nunca sai da API.
 * A conversão é feita pelo {@link ObjectMapperUtil}.</p>
 *
 * <p>Todas as rotas são só do perfil ADMIN (ver {@code SecurityConfig}).</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    /** Regras de negócio de Usuario (injetado pelo construtor gerado pelo Lombok). */
    private final UsuarioIService usuarioService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista os usuários cadastrados na base de dados.
     * Rota: GET http://localhost:8080/usuarios/findall (aceita ?page=0&size=10&sort=id,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link UsuarioGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<UsuarioGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.usuarioService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, UsuarioGetResponseDto.class)));
    }

    /**
     * Busca um usuário pelo ID.
     * Rota: GET http://localhost:8080/usuarios/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link UsuarioGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.usuarioService.findById(id),
                        UsuarioGetResponseDto.class));
    }

    /**
     * Salva um novo usuário na base de dados.
     * Rota: POST http://localhost:8080/usuarios/save
     * @param usuarioPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link UsuarioGetResponseDto} salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody UsuarioPostRequestDto usuarioPostRequestDto) {
        Usuario usuario = objectMapperUtil.map(usuarioPostRequestDto, Usuario.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        usuarioService.save(usuario, usuarioPostRequestDto.getPessoaId()),
                        UsuarioGetResponseDto.class));
    }

    /**
     * Atualiza um usuário existente.
     * Rota: PUT http://localhost:8080/usuarios/update
     * @param usuarioPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link UsuarioGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody UsuarioPutRequestDto usuarioPutRequestDto) {
        Usuario usuario = objectMapperUtil.map(usuarioPutRequestDto, Usuario.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        usuarioService.update(usuario, usuarioPutRequestDto.getPessoaId()),
                        UsuarioGetResponseDto.class));
    }

    /**
     * Deleta um usuário da base de dados.
     * Rota: DELETE http://localhost:8080/usuarios/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.usuarioService.delete(this.usuarioService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
