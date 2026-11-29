package br.com.ifba.material.controller;

import br.com.ifba.material.entity.Partitura;
import br.com.ifba.material.service.PartituraIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por intermediar as requisições REST
 * com as regras de negócio do Service de Partitura.
 *
 * @author anriu
 */

@RestController
@RequestMapping(path = "/partituras")
@RequiredArgsConstructor
public class PartituraController {

    private final PartituraIService partituraService;

    /**
     * Lista todas as partituras cadastradas na base de dados.
     * Rota: GET http://localhost:8080/partituras/findall
     * @return uma entidade de resposta genérica.
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(partituraService.findAll());
    }

    /**
     * Busca uma partitura pelo ID.
     * Rota: GET http://localhost:8080/partituras/findbyid/{id}
     * @param id identificador informado na URL.
     * @return a partitura com status 200 (OK) ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        Partitura partitura = partituraService.findById(id);
        if (partitura == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(partitura);
    }

    /**
     * Busca partituras pelo nome.
     * Rota: GET http://localhost:8080/partituras/findbynome?nome=...
     * @param nome nome informado como parâmetro da URL.
     * @return lista de partituras com status 200 (OK).
     */
    @GetMapping(path = "/findbynome", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByNome(@RequestParam("nome") String nome) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(partituraService.findByNome(nome));
    }

    /**
     * Busca partituras pelo compositor.
     * Rota: GET http://localhost:8080/partituras/findbycompositor?compositor=...
     * @param compositor compositor informado como parâmetro da URL.
     * @return lista de partituras com status 200 (OK).
     */
    @GetMapping(path = "/findbycompositor", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByCompositor(@RequestParam("compositor") String compositor) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(partituraService.findByCompositor(compositor));
    }

    /**
     * Salva uma nova partitura na base de dados.
     * Rota: POST http://localhost:8080/partituras/save
     * @param partitura objeto enviado no corpo da requisição (JSON).
     * @return a partitura salva com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@RequestBody Partitura partitura) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(partituraService.save(partitura));
    }

    /**
     * Atualiza uma partitura existente.
     * Rota: PUT http://localhost:8080/partituras/update
     * @param partitura objeto atualizado enviado no corpo da requisição (com "id").
     * @return a partitura atualizada com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@RequestBody Partitura partitura) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(partituraService.update(partitura));
    }

    /**
     * Deleta uma partitura da base de dados.
     * Rota: DELETE http://localhost:8080/partituras/delete
     * @param partitura objeto a remover, enviado no corpo da requisição (com "id").
     * @return status 200 (OK).
     */
    @DeleteMapping(path = "/delete", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> delete(@RequestBody Partitura partitura) {
        partituraService.delete(partitura);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
