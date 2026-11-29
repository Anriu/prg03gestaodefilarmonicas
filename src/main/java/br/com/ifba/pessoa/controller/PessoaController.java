package br.com.ifba.pessoa.controller;

import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.pessoa.service.PessoaIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por intermediar as requisições REST
 * com as regras de negócio do Service de Pessoa.
 *
 * @author anriu
 */

@RestController
@RequestMapping(path = "/pessoas")
@RequiredArgsConstructor
public class PessoaController {

    private final PessoaIService pessoaService;

    /**
     * Lista todas as pessoas cadastradas na base de dados.
     * Rota: GET http://localhost:8080/pessoas/findall
     * @return uma entidade de resposta genérica.
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(pessoaService.findAll());
    }

    /**
     * Busca uma pessoa pelo ID.
     * Rota: GET http://localhost:8080/pessoas/findbyid/{id}
     * @param id identificador informado na URL.
     * @return a pessoa com status 200 (OK) ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        Pessoa pessoa = pessoaService.findById(id);
        if (pessoa == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(pessoa);
    }

    /**
     * Salva uma nova pessoa na base de dados.
     * Rota: POST http://localhost:8080/pessoas/save
     * @param pessoa objeto enviado no corpo da requisição (JSON), com o campo "tipo".
     * @return a pessoa salva com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@RequestBody Pessoa pessoa) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pessoaService.save(pessoa));
    }

    /**
     * Atualiza uma pessoa existente.
     * Rota: PUT http://localhost:8080/pessoas/update
     * @param pessoa objeto atualizado enviado no corpo da requisição (com "id").
     * @return a pessoa atualizada com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@RequestBody Pessoa pessoa) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(pessoaService.update(pessoa));
    }

    /**
     * Deleta uma pessoa da base de dados.
     * Rota: DELETE http://localhost:8080/pessoas/delete
     * @param pessoa objeto a remover, enviado no corpo da requisição (com "id").
     * @return status 200 (OK).
     */
    @DeleteMapping(path = "/delete", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> delete(@RequestBody Pessoa pessoa) {
        pessoaService.delete(pessoa);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
