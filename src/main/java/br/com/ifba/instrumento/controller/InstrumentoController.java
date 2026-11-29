package br.com.ifba.instrumento.controller;

import br.com.ifba.instrumento.entity.Instrumento;
import br.com.ifba.instrumento.service.InstrumentoIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por intermediar as requisições REST
 * com as regras de negócio do Service de Instrumento.
 *
 * @author anriu
 */

@RestController
@RequestMapping(path = "/instrumentos")
@RequiredArgsConstructor
public class InstrumentoController {

    private final InstrumentoIService instrumentoService;

    /**
     * Lista todos os instrumentos cadastrados na base de dados.
     * @return uma entidade de resposta genérica.
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(instrumentoService.findAll());
    }

    /**
     * Busca um instrumento pelo ID.
     * Rota: GET http://localhost:8080/instrumentos/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o instrumento com status 200 (OK) ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        Instrumento instrumento = instrumentoService.findById(id);
        if (instrumento == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(instrumento);
    }

    /**
     * Lista apenas os instrumentos disponíveis.
     * @return uma entidade de resposta genérica.
     */
    @GetMapping(path = "/listardisponiveis", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> listarDisponiveis() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(instrumentoService.listarDisponiveis());
    }

    /**
     * Salva um novo instrumento na base de dados.
     * @param instrumento objeto enviado no corpo da requisição (JSON).
     * @return o instrumento salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@RequestBody Instrumento instrumento) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(instrumentoService.save(instrumento));
    }

    /**
     * Atualiza um instrumento existente.
     * @param instrumento objeto atualizado enviado no corpo da requisição.
     * @return status 204 (No Content) ou o objeto atualizado.
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@RequestBody Instrumento instrumento) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(instrumentoService.update(instrumento));
    }

    /**
     * Deleta um instrumento da base de dados.
     * Rota: DELETE http://localhost:8080/instrumentos/delete
     */
    @DeleteMapping(path = "/delete", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> delete(@RequestBody Instrumento instrumento) {
        instrumentoService.delete(instrumento);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}