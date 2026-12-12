package br.com.ifba.apresentacao.controller;

import br.com.ifba.apresentacao.dto.ApresentacaoGetResponseDto;
import br.com.ifba.apresentacao.dto.ApresentacaoPostRequestDto;
import br.com.ifba.apresentacao.dto.ApresentacaoPutRequestDto;
import br.com.ifba.apresentacao.entity.Apresentacao;
import br.com.ifba.apresentacao.service.ApresentacaoIService;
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
 * com as regras de negócio do Service de Apresentacao.
 *
 * <p>Recebe e devolve apenas DTOs: a entidade nunca sai da API.
 * A conversão é feita pelo {@link ObjectMapperUtil}.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/apresentacoes")
@RequiredArgsConstructor
public class ApresentacaoController {

    /** Regras de negócio de Apresentacao (injetado pelo construtor gerado pelo Lombok). */
    private final ApresentacaoIService apresentacaoService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista as apresentações cadastradas na base de dados.
     * Rota: GET http://localhost:8080/apresentacoes/findall (aceita ?page=0&size=10&sort=id,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link ApresentacaoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<ApresentacaoGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.apresentacaoService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, ApresentacaoGetResponseDto.class)));
    }

    /**
     * Busca uma apresentação pelo ID.
     * Rota: GET http://localhost:8080/apresentacoes/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link ApresentacaoGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.apresentacaoService.findById(id),
                        ApresentacaoGetResponseDto.class));
    }

    /**
     * Lista as apresentações de hoje em diante, da mais próxima para a mais distante.
     * Rota: GET http://localhost:8080/apresentacoes/listarproximas
     * @return lista de {@link ApresentacaoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/listarproximas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> listarProximas() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.apresentacaoService.listarProximas(),
                        ApresentacaoGetResponseDto.class));
    }

    /**
     * Salva uma nova apresentação na base de dados.
     * Rota: POST http://localhost:8080/apresentacoes/save
     * @param apresentacaoPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link ApresentacaoGetResponseDto} salva com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody ApresentacaoPostRequestDto apresentacaoPostRequestDto) {
        Apresentacao apresentacao = objectMapperUtil.map(apresentacaoPostRequestDto, Apresentacao.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        apresentacaoService.save(apresentacao, apresentacaoPostRequestDto.getMusicoIds(), apresentacaoPostRequestDto.getPartituraIds()),
                        ApresentacaoGetResponseDto.class));
    }

    /**
     * Atualiza uma apresentação existente.
     * Rota: PUT http://localhost:8080/apresentacoes/update
     * @param apresentacaoPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link ApresentacaoGetResponseDto} atualizada com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody ApresentacaoPutRequestDto apresentacaoPutRequestDto) {
        Apresentacao apresentacao = objectMapperUtil.map(apresentacaoPutRequestDto, Apresentacao.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        apresentacaoService.update(apresentacao, apresentacaoPutRequestDto.getMusicoIds(), apresentacaoPutRequestDto.getPartituraIds()),
                        ApresentacaoGetResponseDto.class));
    }

    /**
     * Deleta uma apresentação da base de dados.
     * Rota: DELETE http://localhost:8080/apresentacoes/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.apresentacaoService.delete(this.apresentacaoService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
