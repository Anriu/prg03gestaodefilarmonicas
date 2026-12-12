package br.com.ifba.material.controller;

import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.material.dto.ParteInstrumentalGetResponseDto;
import br.com.ifba.material.dto.ParteInstrumentalPostRequestDto;
import br.com.ifba.material.dto.ParteInstrumentalPutRequestDto;
import br.com.ifba.material.entity.ParteInstrumental;
import br.com.ifba.material.service.ParteInstrumentalIService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Controller responsável por intermediar as requisições REST
 * com as regras de negócio do Service de ParteInstrumental.
 *
 * <p>Recebe e devolve apenas DTOs: a entidade nunca sai da API.
 * A conversão é feita pelo {@link ObjectMapperUtil}.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/partesinstrumentais")
@RequiredArgsConstructor
public class ParteInstrumentalController {

    /** Regras de negócio de ParteInstrumental (injetado pelo construtor gerado pelo Lombok). */
    private final ParteInstrumentalIService parteInstrumentalService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista as partes instrumentais cadastradas na base de dados.
     * Rota: GET http://localhost:8080/partesinstrumentais/findall (aceita ?page=0&size=10&sort=id,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link ParteInstrumentalGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<ParteInstrumentalGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.parteInstrumentalService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, ParteInstrumentalGetResponseDto.class)));
    }

    /**
     * Busca uma parte instrumental pelo ID.
     * Rota: GET http://localhost:8080/partesinstrumentais/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link ParteInstrumentalGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.parteInstrumentalService.findById(id),
                        ParteInstrumentalGetResponseDto.class));
    }

    /**
     * Lista as partes de uma partitura.
     * Rota: GET http://localhost:8080/partesinstrumentais/findbypartitura?partituraId=...
     * @param partituraId ID da partitura.
     * @return lista de {@link ParteInstrumentalGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbypartitura", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByPartitura(@RequestParam("partituraId") Long partituraId) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.parteInstrumentalService.findByPartitura(partituraId),
                        ParteInstrumentalGetResponseDto.class));
    }

    /**
     * Lista as partes destinadas a um naipe, de todas as partituras.
     * Rota: GET http://localhost:8080/partesinstrumentais/findbynaipe?naipe=...
     * @param naipe naipe (ex.: Clarinetes).
     * @return lista de {@link ParteInstrumentalGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbynaipe", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByNaipe(@RequestParam("naipe") String naipe) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.parteInstrumentalService.findByNaipe(naipe),
                        ParteInstrumentalGetResponseDto.class));
    }

    /**
     * Libera ou bloqueia a parte para os alunos estudarem (monitor, maestro ou administração).
     * Rota: PUT http://localhost:8080/partesinstrumentais/liberar/{id}?liberada=true
     * @param id       identificador informado na URL.
     * @param liberada {@code true} para liberar, {@code false} para bloquear.
     * @return o {@link ParteInstrumentalGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/liberar/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> liberarParaAlunos(@PathVariable("id") Long id, @RequestParam("liberada") boolean liberada) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.parteInstrumentalService.liberarParaAlunos(id, liberada),
                        ParteInstrumentalGetResponseDto.class));
    }

    /**
     * Envia o PDF da parte. Substitui o arquivo anterior, se houver.
     * Rota: POST http://localhost:8080/partesinstrumentais/uploadarquivo/{id} (form-data, campo "arquivo")
     * @param id      identificador informado na URL.
     * @param arquivo PDF enviado no campo {@code arquivo} do form-data.
     * @return o {@link ParteInstrumentalGetResponseDto} atualizado com status 200 (OK); 400 se não for PDF; 404 se o ID não existir.
     */
    @PostMapping(path = "/uploadarquivo/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> enviarArquivo(@PathVariable("id") Long id, @RequestParam("arquivo") MultipartFile arquivo) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.parteInstrumentalService.enviarArquivo(id, arquivo),
                        ParteInstrumentalGetResponseDto.class));
    }

    /**
     * Abre o PDF da parte no navegador (ou baixa, no Postman).
     * Rota: GET http://localhost:8080/partesinstrumentais/downloadarquivo/{id}
     * @param id identificador informado na URL.
     * @return o PDF com status 200 (OK), ou 404 se o ID não existir ou o PDF ainda não foi enviado.
     */
    @GetMapping(path = "/downloadarquivo/{id}")
    public ResponseEntity<Resource> baixarArquivo(@PathVariable("id") Long id) {
        Resource pdf = this.parteInstrumentalService.baixarArquivo(id);
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + pdf.getFilename() + "\"")
                .body(pdf);
    }

    /**
     * Salva uma nova parte instrumental na base de dados.
     * Rota: POST http://localhost:8080/partesinstrumentais/save
     * @param parteInstrumentalPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link ParteInstrumentalGetResponseDto} salva com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody ParteInstrumentalPostRequestDto parteInstrumentalPostRequestDto) {
        ParteInstrumental parte = objectMapperUtil.map(parteInstrumentalPostRequestDto, ParteInstrumental.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        parteInstrumentalService.save(parte, parteInstrumentalPostRequestDto.getPartituraId()),
                        ParteInstrumentalGetResponseDto.class));
    }

    /**
     * Atualiza uma parte instrumental existente.
     * Rota: PUT http://localhost:8080/partesinstrumentais/update
     * @param parteInstrumentalPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link ParteInstrumentalGetResponseDto} atualizada com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody ParteInstrumentalPutRequestDto parteInstrumentalPutRequestDto) {
        ParteInstrumental parte = objectMapperUtil.map(parteInstrumentalPutRequestDto, ParteInstrumental.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        parteInstrumentalService.update(parte, parteInstrumentalPutRequestDto.getPartituraId()),
                        ParteInstrumentalGetResponseDto.class));
    }

    /**
     * Deleta uma parte instrumental da base de dados.
     * Rota: DELETE http://localhost:8080/partesinstrumentais/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.parteInstrumentalService.delete(this.parteInstrumentalService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
