package br.com.ifba.escola.controller;

import br.com.ifba.escola.dto.ObservacaoGetResponseDto;
import br.com.ifba.escola.dto.ObservacaoPostRequestDto;
import br.com.ifba.escola.dto.ObservacaoPutRequestDto;
import br.com.ifba.escola.entity.Observacao;
import br.com.ifba.escola.service.ObservacaoIService;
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
 * com as regras de negócio do Service de Observacao.
 *
 * <p>A listagem geral ({@code findall}) é só para administração e maestro. O monitor consulta por aluno
 * e só vê os alunos que acompanha.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/observacoes")
@RequiredArgsConstructor
public class ObservacaoController {

    /** Regras de negócio de Observacao. */
    private final ObservacaoIService observacaoService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista todas as observações (administração e maestro; o monitor consulta por aluno).
     * Rota: GET http://localhost:8080/observacoes/findall (aceita ?page=0&size=10&sort=data,desc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link ObservacaoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<ObservacaoGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.observacaoService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, ObservacaoGetResponseDto.class)));
    }

    /**
     * Lista as observações do aluno, das mais recentes para as mais antigas.
     * Rota: GET http://localhost:8080/observacoes/findbyaluno/{alunoId}
     * @param alunoId identificador do aluno.
     * @return lista de {@link ObservacaoGetResponseDto} com status 200 (OK), ou 403 se o aluno não for acompanhado pelo monitor.
     */
    @GetMapping(path = "/findbyaluno/{alunoId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByAluno(@PathVariable("alunoId") Long alunoId) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(this.observacaoService.findByAluno(alunoId), ObservacaoGetResponseDto.class));
    }

    /**
     * Salva uma nova observação. O usuário logado fica registrado como responsável.
     * Rota: POST http://localhost:8080/observacoes/save
     * @param observacaoPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link ObservacaoGetResponseDto} salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody ObservacaoPostRequestDto observacaoPostRequestDto) {
        Observacao observacao = objectMapperUtil.map(observacaoPostRequestDto, Observacao.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        observacaoService.save(observacao, observacaoPostRequestDto.getAlunoId()),
                        ObservacaoGetResponseDto.class));
    }

    /**
     * Atualiza a observação. Só quem registrou ou a administração.
     * Rota: PUT http://localhost:8080/observacoes/update
     * @param observacaoPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link ObservacaoGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody ObservacaoPutRequestDto observacaoPutRequestDto) {
        Observacao observacao = objectMapperUtil.map(observacaoPutRequestDto, Observacao.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        observacaoService.update(observacao, observacaoPutRequestDto.getAlunoId()),
                        ObservacaoGetResponseDto.class));
    }

    /**
     * Deleta a observação. Só quem registrou ou a administração.
     * Rota: DELETE http://localhost:8080/observacoes/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), 403 se não for de quem registrou ou 404 se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.observacaoService.delete(this.observacaoService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
