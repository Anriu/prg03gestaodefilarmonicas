package br.com.ifba.fardamento.controller;

import br.com.ifba.fardamento.entity.PecaFardamento;
import br.com.ifba.fardamento.entity.TipoPecaFardamento;
import br.com.ifba.fardamento.service.PecaFardamentoIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por intermediar as requisições REST
 * com as regras de negócio do Service de PecaFardamento.
 *
 * @author anriu
 */

@RestController
@RequestMapping(path = "/pecasfardamento")
@RequiredArgsConstructor
public class PecaFardamentoController {

    private final PecaFardamentoIService pecaFardamentoService;

    /**
     * Lista todas as peças de fardamento cadastradas na base de dados.
     * Rota: GET http://localhost:8080/pecasfardamento/findall
     * @return uma entidade de resposta genérica.
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(pecaFardamentoService.findAll());
    }

    /**
     * Busca uma peça de fardamento pelo ID.
     * Rota: GET http://localhost:8080/pecasfardamento/findbyid/{id}
     * @param id identificador informado na URL.
     * @return a peça com status 200 (OK) ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        PecaFardamento peca = pecaFardamentoService.findById(id);
        if (peca == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(peca);
    }

    /**
     * Busca peças pelo tipo.
     * Rota: GET http://localhost:8080/pecasfardamento/findbytipopeca?tipoPeca=BLUSA
     * @param tipoPeca tipo informado como parâmetro da URL (nome da constante do enum).
     * @return lista de peças com status 200 (OK).
     */
    @GetMapping(path = "/findbytipopeca", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByTipoPeca(@RequestParam("tipoPeca") TipoPecaFardamento tipoPeca) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(pecaFardamentoService.findByTipoPeca(tipoPeca));
    }

    /**
     * Busca peças pelo tamanho.
     * Rota: GET http://localhost:8080/pecasfardamento/findbytamanho?tamanho=M
     * @param tamanho tamanho informado como parâmetro da URL.
     * @return lista de peças com status 200 (OK).
     */
    @GetMapping(path = "/findbytamanho", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByTamanho(@RequestParam("tamanho") String tamanho) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(pecaFardamentoService.findByTamanho(tamanho));
    }

    /**
     * Salva uma nova peça de fardamento na base de dados.
     * Rota: POST http://localhost:8080/pecasfardamento/save
     * @param peca objeto enviado no corpo da requisição (JSON).
     * @return a peça salva com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@RequestBody PecaFardamento peca) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pecaFardamentoService.save(peca));
    }

    /**
     * Atualiza uma peça de fardamento existente.
     * Rota: PUT http://localhost:8080/pecasfardamento/update
     * @param peca objeto atualizado enviado no corpo da requisição (com "id").
     * @return a peça atualizada com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@RequestBody PecaFardamento peca) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(pecaFardamentoService.update(peca));
    }

    /**
     * Deleta uma peça de fardamento da base de dados.
     * Rota: DELETE http://localhost:8080/pecasfardamento/delete
     * @param peca objeto a remover, enviado no corpo da requisição (com "id").
     * @return status 200 (OK).
     */
    @DeleteMapping(path = "/delete", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> delete(@RequestBody PecaFardamento peca) {
        pecaFardamentoService.delete(peca);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
