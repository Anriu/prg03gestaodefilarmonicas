package br.com.ifba.escola.controller;

import br.com.ifba.escola.dto.AulaGetResponseDto;
import br.com.ifba.escola.dto.AulaPostRequestDto;
import br.com.ifba.escola.dto.AulaPutRequestDto;
import br.com.ifba.escola.dto.ChamadaPutRequestDto;
import br.com.ifba.escola.dto.PresencaGetResponseDto;
import br.com.ifba.escola.entity.Aula;
import br.com.ifba.escola.service.AulaIService;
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
 * com as regras de negócio do Service de Aula e da chamada.
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/aulas")
@RequiredArgsConstructor
public class AulaController {

    /** Regras de negócio de Aula. */
    private final AulaIService aulaService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista todas as aulas (administração e maestro).
     * Rota: GET http://localhost:8080/aulas/findall (aceita ?page=0&size=10&sort=data,desc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link AulaGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<AulaGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.aulaService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, AulaGetResponseDto.class)));
    }

    /**
     * Lista as aulas do monitor logado.
     * Rota: GET http://localhost:8080/aulas/minhas
     * @return lista de {@link AulaGetResponseDto} com status 200 (OK), ou 403 se não for monitor.
     */
    @GetMapping(path = "/minhas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> minhas() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(this.aulaService.minhas(), AulaGetResponseDto.class));
    }

    /**
     * Busca uma aula pelo ID. Monitor só abre as próprias aulas.
     * Rota: GET http://localhost:8080/aulas/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link AulaGetResponseDto} com status 200 (OK), 403 se for de outro monitor ou 404 se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(this.aulaService.abrir(id), AulaGetResponseDto.class));
    }

    /**
     * Salva uma nova aula.
     * Rota: POST http://localhost:8080/aulas/save
     * @param aulaPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link AulaGetResponseDto} salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody AulaPostRequestDto aulaPostRequestDto) {
        Aula aula = objectMapperUtil.map(aulaPostRequestDto, Aula.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        aulaService.save(aula, aulaPostRequestDto.getMonitorId()),
                        AulaGetResponseDto.class));
    }

    /**
     * Atualiza uma aula existente.
     * Rota: PUT http://localhost:8080/aulas/update
     * @param aulaPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link AulaGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody AulaPutRequestDto aulaPutRequestDto) {
        Aula aula = objectMapperUtil.map(aulaPutRequestDto, Aula.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        aulaService.update(aula, aulaPutRequestDto.getMonitorId()),
                        AulaGetResponseDto.class));
    }

    /**
     * Deleta uma aula e a chamada dela.
     * Rota: DELETE http://localhost:8080/aulas/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), 403 se for de outro monitor ou 404 se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.aulaService.delete(this.aulaService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    /**
     * Mostra a chamada de uma aula.
     * Rota: GET http://localhost:8080/aulas/chamada/{id}
     * @param id identificador da aula.
     * @return lista de {@link PresencaGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/chamada/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> chamada(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(this.aulaService.chamada(id), PresencaGetResponseDto.class));
    }

    /**
     * Registra ou corrige a chamada de uma aula.
     * Rota: PUT http://localhost:8080/aulas/chamada/{id}
     * @param id                   identificador da aula.
     * @param chamadaPutRequestDto situação de cada aluno.
     * @return a chamada completa ({@link PresencaGetResponseDto}) com status 200 (OK).
     */
    @PutMapping(path = "/chamada/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> registrarChamada(@PathVariable("id") Long id,
                                              @Valid @RequestBody ChamadaPutRequestDto chamadaPutRequestDto) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(
                        this.aulaService.registrarChamada(id, chamadaPutRequestDto.getPresencas()),
                        PresencaGetResponseDto.class));
    }
}
