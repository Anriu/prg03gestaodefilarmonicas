package br.com.ifba.fardamento.controller;

import br.com.ifba.fardamento.entity.EntregaFarda;
import br.com.ifba.fardamento.service.EntregaFardaIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por intermediar as requisições REST
 * com as regras de negócio do Service de EntregaFarda.
 *
 * @author anriu
 */

@RestController
@RequestMapping(path = "/entregasfarda")
@RequiredArgsConstructor
public class EntregaFardaController {

    private final EntregaFardaIService entregaFardaService;

    /**
     * Lista todas as entregas de farda cadastradas na base de dados.
     * Rota: GET http://localhost:8080/entregasfarda/findall
     * @return uma entidade de resposta genérica.
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(entregaFardaService.findAll());
    }

    /**
     * Busca uma entrega de farda pelo ID.
     * Rota: GET http://localhost:8080/entregasfarda/findbyid/{id}
     * @param id identificador informado na URL.
     * @return a entrega com status 200 (OK) ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        EntregaFarda entrega = entregaFardaService.findById(id);
        if (entrega == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(entrega);
    }

    /**
     * Lista as entregas feitas a um músico.
     * Rota: GET http://localhost:8080/entregasfarda/findbymusico?musicoId=1
     * @param musicoId ID do músico informado como parâmetro da URL.
     * @return lista de entregas com status 200 (OK).
     */
    @GetMapping(path = "/findbymusico", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByMusico(@RequestParam("musicoId") Long musicoId) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(entregaFardaService.findByMusico(musicoId));
    }

    /**
     * Lista as entregas cuja devolução prevista já passou.
     * Rota: GET http://localhost:8080/entregasfarda/listardevolucoesatrasadas
     * @return lista de entregas atrasadas com status 200 (OK).
     */
    @GetMapping(path = "/listardevolucoesatrasadas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> listarDevolucoesAtrasadas() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(entregaFardaService.listarDevolucoesAtrasadas());
    }

    /**
     * Registra uma nova entrega de farda.
     * Rota: POST http://localhost:8080/entregasfarda/save
     * @param entrega objeto enviado no corpo da requisição (JSON).
     * @return a entrega salva com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@RequestBody EntregaFarda entrega) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(entregaFardaService.save(entrega));
    }

    /**
     * Atualiza uma entrega de farda existente.
     * Rota: PUT http://localhost:8080/entregasfarda/update
     * @param entrega objeto atualizado enviado no corpo da requisição (com "id").
     * @return a entrega atualizada com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@RequestBody EntregaFarda entrega) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(entregaFardaService.update(entrega));
    }

    /**
     * Deleta uma entrega de farda da base de dados.
     * Rota: DELETE http://localhost:8080/entregasfarda/delete
     * @param entrega objeto a remover, enviado no corpo da requisição (com "id").
     * @return status 200 (OK).
     */
    @DeleteMapping(path = "/delete", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> delete(@RequestBody EntregaFarda entrega) {
        entregaFardaService.delete(entrega);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
