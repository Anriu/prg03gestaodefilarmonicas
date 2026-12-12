package br.com.ifba.teoria.controller;

import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.teoria.dto.LicaoAbertaResponseDto;
import br.com.ifba.teoria.dto.LicaoResumoResponseDto;
import br.com.ifba.teoria.dto.QuestaoPublicaResponseDto;
import br.com.ifba.teoria.dto.RespostasPostRequestDto;
import br.com.ifba.teoria.service.LicaoIService;
import br.com.ifba.teoria.service.TeoriaIService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Trilha de teoria musical.
 *
 * <p>Listar e abrir lições é aberto a qualquer pessoa, sem login, e as questões vão sem gabarito.
 * Responder o exercício valendo nota e ver o progresso é só para alunos; a equipe consulta o
 * progresso de um aluno pela rota {@code progressoaluno}.</p>
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/teoria")
@RequiredArgsConstructor
public class TeoriaController {

    /** Lições e questões. */
    private final LicaoIService licaoService;

    /** Correção e progresso. */
    private final TeoriaIService teoriaService;

    /** Converte entidades em DTOs. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista as lições publicadas, na ordem da trilha (aberta ao público).
     * Rota: GET http://localhost:8080/teoria/listarlicoes
     * @return lista de {@link LicaoResumoResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/listarlicoes", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> listarLicoes() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(licaoService.listarPublicadas(), LicaoResumoResponseDto.class));
    }

    /**
     * Abre uma lição publicada com as questões do exercício, sem gabarito (aberta ao público).
     * Rota: GET http://localhost:8080/teoria/abrirlicao/{id}
     * @param id identificador da lição.
     * @return o {@link LicaoAbertaResponseDto} com status 200 (OK), ou 404 se não existir ou não estiver publicada.
     */
    @GetMapping(path = "/abrirlicao/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> abrirLicao(@PathVariable("id") Long id) {
        LicaoAbertaResponseDto licao = objectMapperUtil.map(licaoService.abrirPublicada(id), LicaoAbertaResponseDto.class);
        licao.setQuestoes(objectMapperUtil.mapAll(licaoService.questoesDa(id), QuestaoPublicaResponseDto.class));
        return ResponseEntity.status(HttpStatus.OK).body(licao);
    }

    /**
     * O aluno logado responde o exercício de uma lição e recebe a nota e a correção.
     * Rota: POST http://localhost:8080/teoria/responder/{id}
     * @param id                      identificador da lição.
     * @param respostasPostRequestDto alternativas escolhidas, na ordem das questões.
     * @return o resultado com status 200 (OK).
     */
    @PostMapping(path = "/responder/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> responder(@PathVariable("id") Long id,
                                       @Valid @RequestBody RespostasPostRequestDto respostasPostRequestDto) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(teoriaService.responder(id, respostasPostRequestDto.getRespostas()));
    }

    /**
     * Progresso do aluno logado em cada lição.
     * Rota: GET http://localhost:8080/teoria/meuprogresso
     * @return lista de progresso com status 200 (OK).
     */
    @GetMapping(path = "/meuprogresso", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> meuProgresso() {
        return ResponseEntity.status(HttpStatus.OK).body(teoriaService.meuProgresso());
    }

    /**
     * Progresso de um aluno, para a equipe (monitor só vê os alunos que acompanha).
     * Rota: GET http://localhost:8080/teoria/progressoaluno/{alunoId}
     * @param alunoId identificador do aluno.
     * @return lista de progresso com status 200 (OK), ou 403 se o aluno não for acompanhado pelo monitor.
     */
    @GetMapping(path = "/progressoaluno/{alunoId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> progressoAluno(@PathVariable("alunoId") Long alunoId) {
        return ResponseEntity.status(HttpStatus.OK).body(teoriaService.progressoDoAluno(alunoId));
    }
}
