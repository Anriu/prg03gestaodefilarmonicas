package br.com.ifba.acessorio.controller;

import br.com.ifba.acessorio.dto.MaterialGetResponseDto;
import br.com.ifba.acessorio.dto.MaterialPostRequestDto;
import br.com.ifba.acessorio.dto.MaterialPutRequestDto;
import br.com.ifba.acessorio.entity.Material;
import br.com.ifba.acessorio.service.MaterialIService;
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
 * com as regras de negócio do Service de Material.
 *
 * <p>Recebe e devolve apenas DTOs: a entidade nunca sai da API.
 * A conversão é feita pelo {@link ObjectMapperUtil}.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/materiais")
@RequiredArgsConstructor
public class MaterialController {

    /** Regras de negócio de Material (injetado pelo construtor gerado pelo Lombok). */
    private final MaterialIService materialService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista os materiais cadastrados na base de dados.
     * Rota: GET http://localhost:8080/materiais/findall (aceita ?page=0&size=10&sort=id,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link MaterialGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<MaterialGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.materialService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, MaterialGetResponseDto.class)));
    }

    /**
     * Busca um material pelo ID.
     * Rota: GET http://localhost:8080/materiais/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link MaterialGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.materialService.findById(id),
                        MaterialGetResponseDto.class));
    }

    /**
     * Lista os materiais de um tipo (Palheta, OleoLubrificante, Baqueta, Pele ou Bocal).
     * Rota: GET http://localhost:8080/materiais/findbytipo?tipo=...
     * @param tipo tipo do material.
     * @return lista de {@link MaterialGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbytipo", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByTipo(@RequestParam("tipo") String tipo) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.materialService.findByTipo(tipo),
                        MaterialGetResponseDto.class));
    }

    /**
     * Lista os materiais com estoque baixo, para saber o que comprar.
     * Rota: GET http://localhost:8080/materiais/listarestoquebaixo?limite=5
     * @param limite quantidade a partir da qual o estoque é baixo (padrão: 5).
     * @return lista de {@link MaterialGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/listarestoquebaixo", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> listarEstoqueBaixo(@RequestParam(name = "limite", defaultValue = "5") Integer limite) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.materialService.listarEstoqueBaixo(limite),
                        MaterialGetResponseDto.class));
    }

    /**
     * Salva um novo material na base de dados.
     * Rota: POST http://localhost:8080/materiais/save
     * @param materialPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link MaterialGetResponseDto} salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody MaterialPostRequestDto materialPostRequestDto) {
        Material material = objectMapperUtil.map(materialPostRequestDto, materialPostRequestDto.classeEntidade());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        materialService.save(material),
                        MaterialGetResponseDto.class));
    }

    /**
     * Atualiza um material existente.
     * Rota: PUT http://localhost:8080/materiais/update
     * @param materialPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link MaterialGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody MaterialPutRequestDto materialPutRequestDto) {
        Material material = objectMapperUtil.map(materialPutRequestDto, materialPutRequestDto.classeEntidade());
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        materialService.update(material),
                        MaterialGetResponseDto.class));
    }

    /**
     * Deleta um material da base de dados.
     * Rota: DELETE http://localhost:8080/materiais/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.materialService.delete(this.materialService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
