package br.com.ifba.fardamento.controller;

import br.com.ifba.fardamento.dto.EntregaFardaGetResponseDto;
import br.com.ifba.fardamento.dto.EntregaFardaPostRequestDto;
import br.com.ifba.fardamento.dto.EntregaFardaPutRequestDto;
import br.com.ifba.fardamento.entity.EntregaFarda;
import br.com.ifba.fardamento.service.EntregaFardaIService;
import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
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
 * com as regras de negócio do Service de EntregaFarda.
 *
 * <p>Recebe e devolve apenas DTOs: a entidade nunca sai da API.
 * A conversão é feita pelo {@link ObjectMapperUtil}.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/entregasfarda")
@RequiredArgsConstructor
public class EntregaFardaController {

    /** Regras de negócio de EntregaFarda (injetado pelo construtor gerado pelo Lombok). */
    private final EntregaFardaIService entregaFardaService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista as entregas de farda cadastradas na base de dados.
     * Rota: GET http://localhost:8080/entregasfarda/findall (aceita ?page=0&size=10&sort=id,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link EntregaFardaGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EntregaFardaGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.entregaFardaService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, EntregaFardaGetResponseDto.class)));
    }

    /**
     * Busca uma entrega de farda pelo ID.
     * Rota: GET http://localhost:8080/entregasfarda/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link EntregaFardaGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.entregaFardaService.findById(id),
                        EntregaFardaGetResponseDto.class));
    }

    /**
     * Lista as entregas feitas a um músico.
     * Rota: GET http://localhost:8080/entregasfarda/findbymusico?musicoId=...
     * @param musicoId ID do músico.
     * @return lista de {@link EntregaFardaGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbymusico", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByMusico(@RequestParam("musicoId") Long musicoId) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.entregaFardaService.findByMusico(musicoId),
                        EntregaFardaGetResponseDto.class));
    }

    /**
     * Lista as entregas cuja devolução prevista já passou.
     * Rota: GET http://localhost:8080/entregasfarda/listardevolucoesatrasadas
     * @return lista de {@link EntregaFardaGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/listardevolucoesatrasadas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> listarDevolucoesAtrasadas() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.entregaFardaService.listarDevolucoesAtrasadas(),
                        EntregaFardaGetResponseDto.class));
    }

    /**
     * Salva uma nova entrega de farda na base de dados.
     * Rota: POST http://localhost:8080/entregasfarda/save
     * @param entregaFardaPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link EntregaFardaGetResponseDto} salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody EntregaFardaPostRequestDto entregaFardaPostRequestDto) {
        EntregaFarda entregaFarda = objectMapperUtil.map(entregaFardaPostRequestDto, EntregaFarda.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        entregaFardaService.save(entregaFarda, entregaFardaPostRequestDto.getMusicoId(), entregaFardaPostRequestDto.getPecaIds()),
                        EntregaFardaGetResponseDto.class));
    }

    /**
     * Atualiza uma entrega de farda existente.
     * Rota: PUT http://localhost:8080/entregasfarda/update
     * @param entregaFardaPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link EntregaFardaGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody EntregaFardaPutRequestDto entregaFardaPutRequestDto) {
        EntregaFarda entregaFarda = objectMapperUtil.map(entregaFardaPutRequestDto, EntregaFarda.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        entregaFardaService.update(entregaFarda, entregaFardaPutRequestDto.getMusicoId(), entregaFardaPutRequestDto.getPecaIds()),
                        EntregaFardaGetResponseDto.class));
    }

    /**
     * Deleta uma entrega de farda da base de dados.
     * Rota: DELETE http://localhost:8080/entregasfarda/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.entregaFardaService.delete(this.entregaFardaService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
