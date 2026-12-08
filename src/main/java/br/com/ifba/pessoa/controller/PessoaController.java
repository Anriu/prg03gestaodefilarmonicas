package br.com.ifba.pessoa.controller;

import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.pessoa.dto.PessoaGetResponseDto;
import br.com.ifba.pessoa.dto.PessoaPostRequestDto;
import br.com.ifba.pessoa.dto.PessoaPutRequestDto;
import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.pessoa.service.PessoaIService;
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
 * com as regras de negócio do Service de Pessoa.
 *
 * <p>Recebe e devolve apenas DTOs: a entidade nunca sai da API.
 * A conversão é feita pelo {@link ObjectMapperUtil}.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/pessoas")
@RequiredArgsConstructor
public class PessoaController {

    /** Regras de negócio de Pessoa (injetado pelo construtor gerado pelo Lombok). */
    private final PessoaIService pessoaService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista as pessoas cadastradas na base de dados.
     * Rota: GET http://localhost:8080/pessoas/findall (aceita ?page=0&size=10&sort=id,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link PessoaGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PessoaGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.pessoaService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, PessoaGetResponseDto.class)));
    }

    /**
     * Busca uma pessoa pelo ID.
     * Rota: GET http://localhost:8080/pessoas/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link PessoaGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.pessoaService.findById(id),
                        PessoaGetResponseDto.class));
    }

    /**
     * Salva uma nova pessoa na base de dados.
     * Rota: POST http://localhost:8080/pessoas/save
     * @param pessoaPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link PessoaGetResponseDto} salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody PessoaPostRequestDto pessoaPostRequestDto) {
        Pessoa pessoa = objectMapperUtil.map(pessoaPostRequestDto, pessoaPostRequestDto.classeEntidade());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        pessoaService.save(pessoa, pessoaPostRequestDto.getInstrumentoId(), pessoaPostRequestDto.getMonitorId()),
                        PessoaGetResponseDto.class));
    }

    /**
     * Atualiza uma pessoa existente.
     * Rota: PUT http://localhost:8080/pessoas/update
     * @param pessoaPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link PessoaGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody PessoaPutRequestDto pessoaPutRequestDto) {
        Pessoa pessoa = objectMapperUtil.map(pessoaPutRequestDto, pessoaPutRequestDto.classeEntidade());
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        pessoaService.update(pessoa, pessoaPutRequestDto.getInstrumentoId(), pessoaPutRequestDto.getMonitorId()),
                        PessoaGetResponseDto.class));
    }

    /**
     * Deleta uma pessoa da base de dados.
     * Rota: DELETE http://localhost:8080/pessoas/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.pessoaService.delete(this.pessoaService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
