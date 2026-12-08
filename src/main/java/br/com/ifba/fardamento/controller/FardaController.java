package br.com.ifba.fardamento.controller;

import br.com.ifba.fardamento.dto.FardaGetResponseDto;
import br.com.ifba.fardamento.dto.FardaPostRequestDto;
import br.com.ifba.fardamento.dto.FardaPutRequestDto;
import br.com.ifba.fardamento.entity.Farda;
import br.com.ifba.fardamento.entity.TipoFarda;
import br.com.ifba.fardamento.service.FardaIService;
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
 * com as regras de negócio do Service de Farda.
 *
 * <p>Recebe e devolve apenas DTOs: a entidade nunca sai da API.
 * A conversão é feita pelo {@link ObjectMapperUtil}.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/fardas")
@RequiredArgsConstructor
public class FardaController {

    /** Regras de negócio de Farda (injetado pelo construtor gerado pelo Lombok). */
    private final FardaIService fardaService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista as fardas cadastradas na base de dados.
     * Rota: GET http://localhost:8080/fardas/findall (aceita ?page=0&size=10&sort=id,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link FardaGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<FardaGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.fardaService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, FardaGetResponseDto.class)));
    }

    /**
     * Busca uma farda pelo ID.
     * Rota: GET http://localhost:8080/fardas/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link FardaGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.fardaService.findById(id),
                        FardaGetResponseDto.class));
    }

    /**
     * Busca fardas pelo modelo.
     * Rota: GET http://localhost:8080/fardas/findbytipofarda?tipoFarda=...
     * @param tipoFarda modelo (MASCULINA ou FEMININA).
     * @return lista de {@link FardaGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbytipofarda", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByTipoFarda(@RequestParam("tipoFarda") TipoFarda tipoFarda) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.fardaService.findByTipoFarda(tipoFarda),
                        FardaGetResponseDto.class));
    }

    /**
     * Busca fardas pelo nome do conjunto.
     * Rota: GET http://localhost:8080/fardas/findbynome?nome=...
     * @param nome trecho do nome do conjunto.
     * @return lista de {@link FardaGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbynome", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByNome(@RequestParam("nome") String nome) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.fardaService.findByNome(nome),
                        FardaGetResponseDto.class));
    }

    /**
     * Salva uma nova farda na base de dados.
     * Rota: POST http://localhost:8080/fardas/save
     * @param fardaPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link FardaGetResponseDto} salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody FardaPostRequestDto fardaPostRequestDto) {
        Farda farda = objectMapperUtil.map(fardaPostRequestDto, Farda.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        fardaService.save(farda, fardaPostRequestDto.getPecaIds()),
                        FardaGetResponseDto.class));
    }

    /**
     * Atualiza uma farda existente.
     * Rota: PUT http://localhost:8080/fardas/update
     * @param fardaPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link FardaGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody FardaPutRequestDto fardaPutRequestDto) {
        Farda farda = objectMapperUtil.map(fardaPutRequestDto, Farda.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        fardaService.update(farda, fardaPutRequestDto.getPecaIds()),
                        FardaGetResponseDto.class));
    }

    /**
     * Deleta uma farda da base de dados.
     * Rota: DELETE http://localhost:8080/fardas/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.fardaService.delete(this.fardaService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
