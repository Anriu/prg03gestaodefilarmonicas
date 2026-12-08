package br.com.ifba.material.controller;

import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.material.dto.EstanteGetResponseDto;
import br.com.ifba.material.dto.EstantePostRequestDto;
import br.com.ifba.material.dto.EstantePutRequestDto;
import br.com.ifba.material.entity.Estante;
import br.com.ifba.material.service.EstanteIService;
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
 * com as regras de negócio do Service de Estante.
 *
 * <p>Recebe e devolve apenas DTOs: a entidade nunca sai da API.
 * A conversão é feita pelo {@link ObjectMapperUtil}.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/estantes")
@RequiredArgsConstructor
public class EstanteController {

    /** Regras de negócio de Estante (injetado pelo construtor gerado pelo Lombok). */
    private final EstanteIService estanteService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista as estantes cadastradas na base de dados.
     * Rota: GET http://localhost:8080/estantes/findall (aceita ?page=0&size=10&sort=id,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link EstanteGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<EstanteGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.estanteService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, EstanteGetResponseDto.class)));
    }

    /**
     * Busca uma estante pelo ID.
     * Rota: GET http://localhost:8080/estantes/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link EstanteGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.estanteService.findById(id),
                        EstanteGetResponseDto.class));
    }

    /**
     * Busca estantes pelo modelo.
     * Rota: GET http://localhost:8080/estantes/findbymodelo?modelo=...
     * @param modelo trecho do modelo.
     * @return lista de {@link EstanteGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbymodelo", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByModelo(@RequestParam("modelo") String modelo) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.estanteService.findByModelo(modelo),
                        EstanteGetResponseDto.class));
    }

    /**
     * Salva uma nova estante na base de dados.
     * Rota: POST http://localhost:8080/estantes/save
     * @param estantePostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link EstanteGetResponseDto} salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody EstantePostRequestDto estantePostRequestDto) {
        Estante estante = objectMapperUtil.map(estantePostRequestDto, Estante.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        estanteService.save(estante),
                        EstanteGetResponseDto.class));
    }

    /**
     * Atualiza uma estante existente.
     * Rota: PUT http://localhost:8080/estantes/update
     * @param estantePutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link EstanteGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody EstantePutRequestDto estantePutRequestDto) {
        Estante estante = objectMapperUtil.map(estantePutRequestDto, Estante.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        estanteService.update(estante),
                        EstanteGetResponseDto.class));
    }

    /**
     * Deleta uma estante da base de dados.
     * Rota: DELETE http://localhost:8080/estantes/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.estanteService.delete(this.estanteService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
