package br.com.ifba.fardamento.controller;

import br.com.ifba.fardamento.dto.PecaFardamentoGetResponseDto;
import br.com.ifba.fardamento.dto.PecaFardamentoPostRequestDto;
import br.com.ifba.fardamento.dto.PecaFardamentoPutRequestDto;
import br.com.ifba.fardamento.entity.PecaFardamento;
import br.com.ifba.fardamento.entity.TipoPecaFardamento;
import br.com.ifba.fardamento.service.PecaFardamentoIService;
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
 * com as regras de negócio do Service de PecaFardamento.
 *
 * <p>Recebe e devolve apenas DTOs: a entidade nunca sai da API.
 * A conversão é feita pelo {@link ObjectMapperUtil}.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/pecasfardamento")
@RequiredArgsConstructor
public class PecaFardamentoController {

    /** Regras de negócio de PecaFardamento (injetado pelo construtor gerado pelo Lombok). */
    private final PecaFardamentoIService pecaFardamentoService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista as peças de fardamento cadastradas na base de dados.
     * Rota: GET http://localhost:8080/pecasfardamento/findall (aceita ?page=0&size=10&sort=id,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link PecaFardamentoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PecaFardamentoGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.pecaFardamentoService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, PecaFardamentoGetResponseDto.class)));
    }

    /**
     * Busca uma peça de fardamento pelo ID.
     * Rota: GET http://localhost:8080/pecasfardamento/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link PecaFardamentoGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.pecaFardamentoService.findById(id),
                        PecaFardamentoGetResponseDto.class));
    }

    /**
     * Busca peças pelo tipo.
     * Rota: GET http://localhost:8080/pecasfardamento/findbytipopeca?tipoPeca=...
     * @param tipoPeca tipo da peça (ex.: BLUSA).
     * @return lista de {@link PecaFardamentoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbytipopeca", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByTipoPeca(@RequestParam("tipoPeca") TipoPecaFardamento tipoPeca) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.pecaFardamentoService.findByTipoPeca(tipoPeca),
                        PecaFardamentoGetResponseDto.class));
    }

    /**
     * Busca peças pelo tamanho.
     * Rota: GET http://localhost:8080/pecasfardamento/findbytamanho?tamanho=...
     * @param tamanho tamanho (ex.: M).
     * @return lista de {@link PecaFardamentoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbytamanho", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByTamanho(@RequestParam("tamanho") String tamanho) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.pecaFardamentoService.findByTamanho(tamanho),
                        PecaFardamentoGetResponseDto.class));
    }

    /**
     * Salva uma nova peça de fardamento na base de dados.
     * Rota: POST http://localhost:8080/pecasfardamento/save
     * @param pecaFardamentoPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link PecaFardamentoGetResponseDto} salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody PecaFardamentoPostRequestDto pecaFardamentoPostRequestDto) {
        PecaFardamento pecaFardamento = objectMapperUtil.map(pecaFardamentoPostRequestDto, PecaFardamento.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        pecaFardamentoService.save(pecaFardamento),
                        PecaFardamentoGetResponseDto.class));
    }

    /**
     * Atualiza uma peça de fardamento existente.
     * Rota: PUT http://localhost:8080/pecasfardamento/update
     * @param pecaFardamentoPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link PecaFardamentoGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody PecaFardamentoPutRequestDto pecaFardamentoPutRequestDto) {
        PecaFardamento pecaFardamento = objectMapperUtil.map(pecaFardamentoPutRequestDto, PecaFardamento.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        pecaFardamentoService.update(pecaFardamento),
                        PecaFardamentoGetResponseDto.class));
    }

    /**
     * Deleta uma peça de fardamento da base de dados.
     * Rota: DELETE http://localhost:8080/pecasfardamento/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.pecaFardamentoService.delete(this.pecaFardamentoService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
