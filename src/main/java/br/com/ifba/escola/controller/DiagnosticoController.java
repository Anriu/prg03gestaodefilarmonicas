package br.com.ifba.escola.controller;

import br.com.ifba.escola.dto.DiagnosticoGetResponseDto;
import br.com.ifba.escola.dto.DiagnosticoPostRequestDto;
import br.com.ifba.escola.dto.DiagnosticoPutRequestDto;
import br.com.ifba.escola.entity.Diagnostico;
import br.com.ifba.escola.service.DiagnosticoIService;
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
 * com as regras de negócio do Service de Diagnostico.
 *
 * <p>A listagem geral ({@code findall}) é só para administração e maestro. O monitor consulta por aluno
 * e só vê os alunos que acompanha.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/diagnosticos")
@RequiredArgsConstructor
public class DiagnosticoController {

    /** Regras de negócio de Diagnostico. */
    private final DiagnosticoIService diagnosticoService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista todos os diagnósticos (administração e maestro; o monitor consulta por aluno).
     * Rota: GET http://localhost:8080/diagnosticos/findall (aceita ?page=0&size=10&sort=data,desc)
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link DiagnosticoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<DiagnosticoGetResponseDto>> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.diagnosticoService.findAll(pageable).map(c -> objectMapperUtil.
                        map(c, DiagnosticoGetResponseDto.class)));
    }

    /**
     * Lista os diagnósticos do aluno, dos mais recentes para os mais antigos.
     * Rota: GET http://localhost:8080/diagnosticos/findbyaluno/{alunoId}
     * @param alunoId identificador do aluno.
     * @return lista de {@link DiagnosticoGetResponseDto} com status 200 (OK), ou 403 se o aluno não for acompanhado pelo monitor.
     */
    @GetMapping(path = "/findbyaluno/{alunoId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByAluno(@PathVariable("alunoId") Long alunoId) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(this.diagnosticoService.findByAluno(alunoId), DiagnosticoGetResponseDto.class));
    }

    /**
     * Lista os diagnósticos que indicam alunos prontos para tocar com a banda (administração e maestro).
     * Rota: GET http://localhost:8080/diagnosticos/listarprontosparabanda
     * @return lista de {@link DiagnosticoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/listarprontosparabanda", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> listarProntosParaBanda() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(this.diagnosticoService.listarProntosParaBanda(), DiagnosticoGetResponseDto.class));
    }

    /**
     * Salva um novo diagnóstico. O usuário logado fica registrado como responsável.
     * Rota: POST http://localhost:8080/diagnosticos/save
     * @param diagnosticoPostRequestDto dados recebidos no corpo da requisição (JSON), sem o id.
     * @return o {@link DiagnosticoGetResponseDto} salvo com status 201 (Created).
     */
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody DiagnosticoPostRequestDto diagnosticoPostRequestDto) {
        Diagnostico diagnostico = objectMapperUtil.map(diagnosticoPostRequestDto, Diagnostico.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        diagnosticoService.save(diagnostico, diagnosticoPostRequestDto.getAlunoId()),
                        DiagnosticoGetResponseDto.class));
    }

    /**
     * Atualiza o diagnóstico. Só quem registrou ou a administração.
     * Rota: PUT http://localhost:8080/diagnosticos/update
     * @param diagnosticoPutRequestDto dados recebidos no corpo da requisição (JSON), com o id.
     * @return o {@link DiagnosticoGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/update", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@Valid @RequestBody DiagnosticoPutRequestDto diagnosticoPutRequestDto) {
        Diagnostico diagnostico = objectMapperUtil.map(diagnosticoPutRequestDto, Diagnostico.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        diagnosticoService.update(diagnostico, diagnosticoPutRequestDto.getAlunoId()),
                        DiagnosticoGetResponseDto.class));
    }

    /**
     * Deleta o diagnóstico. Só quem registrou ou a administração.
     * Rota: DELETE http://localhost:8080/diagnosticos/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), 403 se não for de quem registrou ou 404 se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.diagnosticoService.delete(this.diagnosticoService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
