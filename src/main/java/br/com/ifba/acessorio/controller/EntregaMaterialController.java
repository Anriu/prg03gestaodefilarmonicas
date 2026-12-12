package br.com.ifba.acessorio.controller;

import br.com.ifba.acessorio.dto.EntregaMaterialGetResponseDto;
import br.com.ifba.acessorio.dto.EntregaMaterialPostRequestDto;
import br.com.ifba.acessorio.dto.EntregaMaterialPutRequestDto;
import br.com.ifba.acessorio.entity.EntregaMaterial;
import br.com.ifba.acessorio.service.EntregaMaterialIService;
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
 * com as regras de negócio do Service de EntregaMaterial.
 *
 * <p>Recebe e devolve apenas DTOs: a entidade nunca sai da API.
 * A conversão é feita pelo {@link ObjectMapperUtil}.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/entregasmaterial")
@RequiredArgsConstructor
public class EntregaMaterialController {

    /** Regras de negócio de EntregaMaterial (injetado pelo construtor gerado pelo Lombok). */
    private final EntregaMaterialIService entregaMaterialService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista as entregas de material cadastradas na base de dados.
     * Rota: GET http://localhost:8080/entregasmaterial/findall (aceita ?page=0&size=10&sort=id,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link EntregaMaterialGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EntregaMaterialGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.entregaMaterialService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, EntregaMaterialGetResponseDto.class)));
    }

    /**
     * Busca uma entrega de material pelo ID.
     * Rota: GET http://localhost:8080/entregasmaterial/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link EntregaMaterialGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.entregaMaterialService.findById(id),
                        EntregaMaterialGetResponseDto.class));
    }

    /**
     * Lista as entregas de material feitas a um músico.
     * Rota: GET http://localhost:8080/entregasmaterial/findbymusico?musicoId=...
     * @param musicoId ID do músico.
     * @return lista de {@link EntregaMaterialGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbymusico", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByMusico(@RequestParam("musicoId") Long musicoId) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.entregaMaterialService.findByMusico(musicoId),
                        EntregaMaterialGetResponseDto.class));
    }

    /**
     * Salva uma nova entrega de material na base de dados.
     * Rota: POST http://localhost:8080/entregasmaterial/save
     * @param entregaMaterialPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link EntregaMaterialGetResponseDto} salva com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody EntregaMaterialPostRequestDto entregaMaterialPostRequestDto) {
        EntregaMaterial entregaMaterial = objectMapperUtil.map(entregaMaterialPostRequestDto, EntregaMaterial.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        entregaMaterialService.save(entregaMaterial, entregaMaterialPostRequestDto.getMusicoId(), entregaMaterialPostRequestDto.getMaterialId()),
                        EntregaMaterialGetResponseDto.class));
    }

    /**
     * Atualiza uma entrega de material existente.
     * Rota: PUT http://localhost:8080/entregasmaterial/update
     * @param entregaMaterialPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link EntregaMaterialGetResponseDto} atualizada com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody EntregaMaterialPutRequestDto entregaMaterialPutRequestDto) {
        EntregaMaterial entregaMaterial = objectMapperUtil.map(entregaMaterialPutRequestDto, EntregaMaterial.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        entregaMaterialService.update(entregaMaterial, entregaMaterialPutRequestDto.getMusicoId(), entregaMaterialPutRequestDto.getMaterialId()),
                        EntregaMaterialGetResponseDto.class));
    }

    /**
     * Deleta uma entrega de material da base de dados.
     * Rota: DELETE http://localhost:8080/entregasmaterial/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.entregaMaterialService.delete(this.entregaMaterialService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
