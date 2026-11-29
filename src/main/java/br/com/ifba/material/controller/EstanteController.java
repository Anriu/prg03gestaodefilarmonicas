package br.com.ifba.material.controller;

import br.com.ifba.material.entity.Estante;
import br.com.ifba.material.service.EstanteIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por intermediar as requisições REST
 * com as regras de negócio do Service de Estante.
 *
 * @author anriu
 */

@RestController
@RequestMapping(path = "/estantes")
@RequiredArgsConstructor
public class EstanteController {

    private final EstanteIService estanteService;

    /**
     * Lista todas as estantes cadastradas na base de dados.
     * Rota: GET http://localhost:8080/estantes/findall
     * @return uma entidade de resposta genérica.
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(estanteService.findAll());
    }

    /**
     * Busca uma estante pelo ID.
     * Rota: GET http://localhost:8080/estantes/findbyid/{id}
     * @param id identificador informado na URL.
     * @return a estante com status 200 (OK) ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        Estante estante = estanteService.findById(id);
        if (estante == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(estante);
    }

    /**
     * Busca estantes pelo modelo.
     * Rota: GET http://localhost:8080/estantes/findbymodelo?modelo=...
     * @param modelo modelo informado como parâmetro da URL.
     * @return lista de estantes com status 200 (OK).
     */
    @GetMapping(path = "/findbymodelo", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByModelo(@RequestParam("modelo") String modelo) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(estanteService.findByModelo(modelo));
    }

    /**
     * Salva uma nova estante na base de dados.
     * Rota: POST http://localhost:8080/estantes/save
     * @param estante objeto enviado no corpo da requisição (JSON).
     * @return a estante salva com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@RequestBody Estante estante) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(estanteService.save(estante));
    }

    /**
     * Atualiza uma estante existente.
     * Rota: PUT http://localhost:8080/estantes/update
     * @param estante objeto atualizado enviado no corpo da requisição (com "id").
     * @return a estante atualizada com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@RequestBody Estante estante) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(estanteService.update(estante));
    }

    /**
     * Deleta uma estante da base de dados.
     * Rota: DELETE http://localhost:8080/estantes/delete
     * @param estante objeto a remover, enviado no corpo da requisição (com "id").
     * @return status 200 (OK).
     */
    @DeleteMapping(path = "/delete", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> delete(@RequestBody Estante estante) {
        estanteService.delete(estante);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
