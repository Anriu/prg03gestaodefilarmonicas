package br.com.ifba.teoria.controller;

import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.teoria.dto.QuestaoGetResponseDto;
import br.com.ifba.teoria.dto.QuestaoPostRequestDto;
import br.com.ifba.teoria.dto.QuestaoPutRequestDto;
import br.com.ifba.teoria.entity.Questao;
import br.com.ifba.teoria.service.LicaoIService;
import br.com.ifba.teoria.service.QuestaoIService;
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
 * com as regras de negócio do Service de Questao (cadastro feito pela equipe, com gabarito).
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/questoes")
@RequiredArgsConstructor
public class QuestaoController {

    /** Regras de negócio de Questao. */
    private final QuestaoIService questaoService;

    /** Usado para listar as questões de uma lição. */
    private final LicaoIService licaoService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista todas as questões, com gabarito.
     * Rota: GET http://localhost:8080/questoes/findall (aceita ?page=0&size=10&sort=id,asc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link QuestaoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<QuestaoGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.questaoService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, QuestaoGetResponseDto.class)));
    }

    /**
     * Lista as questões de uma lição, com gabarito.
     * Rota: GET http://localhost:8080/questoes/findbylicao/{licaoId}
     * @param licaoId identificador da lição.
     * @return lista de {@link QuestaoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findbylicao/{licaoId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByLicao(@PathVariable("licaoId") Long licaoId) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(this.licaoService.questoesDa(licaoId), QuestaoGetResponseDto.class));
    }

    /**
     * Busca uma questão pelo ID.
     * Rota: GET http://localhost:8080/questoes/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link QuestaoGetResponseDto} com status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(this.questaoService.findById(id), QuestaoGetResponseDto.class));
    }

    /**
     * Salva uma nova questão.
     * Rota: POST http://localhost:8080/questoes/save
     * @param questaoPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link QuestaoGetResponseDto} salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody QuestaoPostRequestDto questaoPostRequestDto) {
        Questao questao = objectMapperUtil.map(questaoPostRequestDto, Questao.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        questaoService.save(questao, questaoPostRequestDto.getLicaoId()),
                        QuestaoGetResponseDto.class));
    }

    /**
     * Atualiza uma questão existente.
     * Rota: PUT http://localhost:8080/questoes/update
     * @param questaoPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link QuestaoGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody QuestaoPutRequestDto questaoPutRequestDto) {
        Questao questao = objectMapperUtil.map(questaoPutRequestDto, Questao.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        questaoService.update(questao, questaoPutRequestDto.getLicaoId()),
                        QuestaoGetResponseDto.class));
    }

    /**
     * Deleta uma questão.
     * Rota: DELETE http://localhost:8080/questoes/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.questaoService.delete(this.questaoService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
