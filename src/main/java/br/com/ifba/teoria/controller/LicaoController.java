package br.com.ifba.teoria.controller;

import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.teoria.dto.LicaoGetResponseDto;
import br.com.ifba.teoria.dto.LicaoPostRequestDto;
import br.com.ifba.teoria.dto.LicaoPutRequestDto;
import br.com.ifba.teoria.entity.Licao;
import br.com.ifba.teoria.service.LicaoIService;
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
 * com as regras de negócio do Service de Licao (cadastro feito pela equipe).
 * A trilha pública fica no {@link TeoriaController}.
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/licoes")
@RequiredArgsConstructor
public class LicaoController {

    /** Regras de negócio de Licao. */
    private final LicaoIService licaoService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista todas as lições, publicadas ou não.
     * Rota: GET http://localhost:8080/licoes/findall (aceita ?page=0&size=10&sort=ordem,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link LicaoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<LicaoGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.licaoService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, LicaoGetResponseDto.class)));
    }

    /**
     * Busca uma lição pelo ID.
     * Rota: GET http://localhost:8080/licoes/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link LicaoGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(this.licaoService.findById(id), LicaoGetResponseDto.class));
    }

    /**
     * Salva uma nova lição.
     * Rota: POST http://localhost:8080/licoes/save
     * @param licaoPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link LicaoGetResponseDto} salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody LicaoPostRequestDto licaoPostRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        licaoService.save(objectMapperUtil.map(licaoPostRequestDto, Licao.class)),
                        LicaoGetResponseDto.class));
    }

    /**
     * Atualiza uma lição existente.
     * Rota: PUT http://localhost:8080/licoes/update
     * @param licaoPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link LicaoGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody LicaoPutRequestDto licaoPutRequestDto) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        licaoService.update(objectMapperUtil.map(licaoPutRequestDto, Licao.class)),
                        LicaoGetResponseDto.class));
    }

    /**
     * Deleta uma lição. Se ela tiver questões ou tentativas, o banco recusa e a resposta é 409.
     * Rota: DELETE http://localhost:8080/licoes/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), 404 se não existir ou 409 se ainda tiver questões.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.licaoService.delete(this.licaoService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
