package br.com.ifba.instrumento.controller;

import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.instrumento.dto.InstrumentoGetResponseDto;
import br.com.ifba.instrumento.dto.InstrumentoPostRequestDto;
import br.com.ifba.instrumento.dto.InstrumentoPutRequestDto;
import br.com.ifba.instrumento.entity.Instrumento;
import br.com.ifba.instrumento.service.InstrumentoIService;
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
 * com as regras de negócio do Service de Instrumento.
 *
 * <p>Recebe e devolve apenas DTOs: a entidade nunca sai da API.
 * A conversão é feita pelo {@link ObjectMapperUtil}.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/instrumentos")
@RequiredArgsConstructor
public class InstrumentoController {

    /** Regras de negócio de Instrumento (injetado pelo construtor gerado pelo Lombok). */
    private final InstrumentoIService instrumentoService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista os instrumentos cadastrados na base de dados.
     * Rota: GET http://localhost:8080/instrumentos/findall (aceita ?page=0&size=10&sort=id,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link InstrumentoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<InstrumentoGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.instrumentoService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, InstrumentoGetResponseDto.class)));
    }

    /**
     * Busca um instrumento pelo ID.
     * Rota: GET http://localhost:8080/instrumentos/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link InstrumentoGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.instrumentoService.findById(id),
                        InstrumentoGetResponseDto.class));
    }

    /**
     * Lista apenas os instrumentos disponíveis (sem aluno).
     * Rota: GET http://localhost:8080/instrumentos/listardisponiveis
     * @return lista de {@link InstrumentoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/listardisponiveis", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> listarDisponiveis() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.instrumentoService.listarDisponiveis(),
                        InstrumentoGetResponseDto.class));
    }

    /**
     * Salva um novo instrumento na base de dados.
     * Rota: POST http://localhost:8080/instrumentos/save
     * @param instrumentoPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link InstrumentoGetResponseDto} salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody InstrumentoPostRequestDto instrumentoPostRequestDto) {
        Instrumento instrumento = objectMapperUtil.map(instrumentoPostRequestDto, instrumentoPostRequestDto.classeEntidade());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        instrumentoService.save(instrumento),
                        InstrumentoGetResponseDto.class));
    }

    /**
     * Atualiza um instrumento existente.
     * Rota: PUT http://localhost:8080/instrumentos/update
     * @param instrumentoPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link InstrumentoGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody InstrumentoPutRequestDto instrumentoPutRequestDto) {
        Instrumento instrumento = objectMapperUtil.map(instrumentoPutRequestDto, instrumentoPutRequestDto.classeEntidade());
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        instrumentoService.update(instrumento),
                        InstrumentoGetResponseDto.class));
    }

    /**
     * Deleta um instrumento da base de dados.
     * Rota: DELETE http://localhost:8080/instrumentos/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.instrumentoService.delete(this.instrumentoService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
