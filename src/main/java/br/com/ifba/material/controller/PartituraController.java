package br.com.ifba.material.controller;

import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.material.dto.PartituraGetResponseDto;
import br.com.ifba.material.dto.PartituraPostRequestDto;
import br.com.ifba.material.dto.PartituraPutRequestDto;
import br.com.ifba.material.entity.Partitura;
import br.com.ifba.material.entity.TipoMusica;
import br.com.ifba.material.service.PartituraIService;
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
 * com as regras de negócio do Service de Partitura.
 *
 * <p>Recebe e devolve apenas DTOs: a entidade nunca sai da API.
 * A conversão é feita pelo {@link ObjectMapperUtil}.</p>
 *
 * <p>As partes de cada voz ficam em {@code /partesinstrumentais}.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/partituras")
@RequiredArgsConstructor
public class PartituraController {

    /** Regras de negócio de Partitura (injetado pelo construtor gerado pelo Lombok). */
    private final PartituraIService partituraService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista as partituras cadastradas na base de dados.
     * Rota: GET http://localhost:8080/partituras/findall (aceita ?page=0&size=10&sort=id,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link PartituraGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<PartituraGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.partituraService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, PartituraGetResponseDto.class)));
    }

    /**
     * Busca uma partitura pelo ID.
     * Rota: GET http://localhost:8080/partituras/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link PartituraGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.partituraService.findById(id),
                        PartituraGetResponseDto.class));
    }

    /**
     * Busca partituras pelo nome.
     * Rota: GET http://localhost:8080/partituras/findbynome?nome=...
     * @param nome trecho do nome.
     * @return lista de {@link PartituraGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbynome", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByNome(@RequestParam("nome") String nome) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.partituraService.findByNome(nome),
                        PartituraGetResponseDto.class));
    }

    /**
     * Busca partituras pelo compositor.
     * Rota: GET http://localhost:8080/partituras/findbycompositor?compositor=...
     * @param compositor trecho do compositor.
     * @return lista de {@link PartituraGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbycompositor", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByCompositor(@RequestParam("compositor") String compositor) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.partituraService.findByCompositor(compositor),
                        PartituraGetResponseDto.class));
    }

    /**
     * Lista as partituras de um formato (MUSICA_UNICA, POT_POURRI, MEDLEY ou FANTASIA).
     * Rota: GET http://localhost:8080/partituras/findbytipo?tipo=...
     * @param tipo formato da obra.
     * @return lista de {@link PartituraGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbytipo", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByTipo(@RequestParam("tipo") TipoMusica tipo) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.partituraService.findByTipo(tipo),
                        PartituraGetResponseDto.class));
    }

    /**
     * Envia o PDF da grade do maestro. Substitui o arquivo anterior, se houver.
     * Rota: POST http://localhost:8080/partituras/uploadgrade/{id} (form-data, campo "arquivo")
     * @param id      identificador informado na URL.
     * @param arquivo PDF enviado no campo {@code arquivo} do form-data.
     * @return o {@link PartituraGetResponseDto} atualizado com status 200 (OK); 400 se não for PDF; 404 se o ID não existir.
     */
    @PostMapping(path = "/uploadgrade/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> enviarGrade(@PathVariable("id") Long id, @RequestParam("arquivo") MultipartFile arquivo) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.partituraService.enviarGrade(id, arquivo),
                        PartituraGetResponseDto.class));
    }

    /**
     * Abre o PDF da grade do maestro no navegador (ou baixa, no Postman).
     * Rota: GET http://localhost:8080/partituras/downloadgrade/{id}
     * @param id identificador informado na URL.
     * @return o PDF com status 200 (OK), ou 404 se o ID não existir ou o PDF ainda não foi enviado.
     */
    @GetMapping(path = "/downloadgrade/{id}")
    public ResponseEntity<Resource> baixarGrade(@PathVariable("id") Long id) {
        Resource pdf = this.partituraService.baixarGrade(id);
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + pdf.getFilename() + "\"")
                .body(pdf);
    }

    /**
     * Salva uma nova partitura na base de dados.
     * Rota: POST http://localhost:8080/partituras/save
     * @param partituraPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link PartituraGetResponseDto} salva com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody PartituraPostRequestDto partituraPostRequestDto) {
        Partitura partitura = objectMapperUtil.map(partituraPostRequestDto, Partitura.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        partituraService.save(partitura),
                        PartituraGetResponseDto.class));
    }

    /**
     * Atualiza uma partitura existente.
     * Rota: PUT http://localhost:8080/partituras/update
     * @param partituraPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link PartituraGetResponseDto} atualizada com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody PartituraPutRequestDto partituraPutRequestDto) {
        Partitura partitura = objectMapperUtil.map(partituraPutRequestDto, Partitura.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        partituraService.update(partitura),
                        PartituraGetResponseDto.class));
    }

    /**
     * Deleta uma partitura da base de dados.
     * Rota: DELETE http://localhost:8080/partituras/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.partituraService.delete(this.partituraService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
