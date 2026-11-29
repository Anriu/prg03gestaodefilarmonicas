package br.com.ifba.fardamento.controller;

import br.com.ifba.fardamento.entity.Farda;
import br.com.ifba.fardamento.entity.TipoFarda;
import br.com.ifba.fardamento.service.FardaIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por intermediar as requisições REST
 * com as regras de negócio do Service de Farda.
 *
 * @author anriu
 */

@RestController
@RequestMapping(path = "/fardas")
@RequiredArgsConstructor
public class FardaController {

    private final FardaIService fardaService;

    /**
     * Lista todas as fardas cadastradas na base de dados.
     * Rota: GET http://localhost:8080/fardas/findall
     * @return uma entidade de resposta genérica.
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(fardaService.findAll());
    }

    /**
     * Busca uma farda pelo ID.
     * Rota: GET http://localhost:8080/fardas/findbyid/{id}
     * @param id identificador informado na URL.
     * @return a farda com status 200 (OK) ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        Farda farda = fardaService.findById(id);
        if (farda == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(farda);
    }

    /**
     * Busca fardas pelo modelo.
     * Rota: GET http://localhost:8080/fardas/findbytipofarda?tipoFarda=MASCULINA
     * @param tipoFarda modelo informado como parâmetro da URL (MASCULINA ou FEMININA).
     * @return lista de fardas com status 200 (OK).
     */
    @GetMapping(path = "/findbytipofarda", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByTipoFarda(@RequestParam("tipoFarda") TipoFarda tipoFarda) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(fardaService.findByTipoFarda(tipoFarda));
    }

    /**
     * Busca fardas pelo nome do conjunto.
     * Rota: GET http://localhost:8080/fardas/findbynome?nome=...
     * @param nome trecho do nome informado como parâmetro da URL.
     * @return lista de fardas com status 200 (OK).
     */
    @GetMapping(path = "/findbynome", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByNome(@RequestParam("nome") String nome) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(fardaService.findByNome(nome));
    }

    /**
     * Salva uma nova farda na base de dados.
     * Rota: POST http://localhost:8080/fardas/save
     * @param farda objeto enviado no corpo da requisição (JSON).
     * @return a farda salva com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@RequestBody Farda farda) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fardaService.save(farda));
    }

    /**
     * Atualiza uma farda existente.
     * Rota: PUT http://localhost:8080/fardas/update
     * @param farda objeto atualizado enviado no corpo da requisição (com "id").
     * @return a farda atualizada com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@RequestBody Farda farda) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(fardaService.update(farda));
    }

    /**
     * Deleta uma farda da base de dados.
     * Rota: DELETE http://localhost:8080/fardas/delete
     * @param farda objeto a remover, enviado no corpo da requisição (com "id").
     * @return status 200 (OK).
     */
    @DeleteMapping(path = "/delete", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> delete(@RequestBody Farda farda) {
        fardaService.delete(farda);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
