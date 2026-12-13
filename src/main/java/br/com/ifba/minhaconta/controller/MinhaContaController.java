package br.com.ifba.minhaconta.controller;

import br.com.ifba.acessorio.dto.EntregaMaterialGetResponseDto;
import br.com.ifba.apresentacao.dto.ApresentacaoGetResponseDto;
import br.com.ifba.escola.dto.AulaGetResponseDto;
import br.com.ifba.fardamento.dto.EntregaFardaGetResponseDto;
import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.material.dto.ParteInstrumentalGetResponseDto;
import br.com.ifba.minhaconta.service.MinhaContaIService;
import br.com.ifba.pessoa.dto.PessoaGetResponseDto;
import br.com.ifba.usuario.dto.SenhaPutRequestDto;
import br.com.ifba.usuario.dto.TokenGetResponseDto;
import br.com.ifba.usuario.dto.UsuarioGetResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Rotas do próprio usuário logado. Qualquer perfil acessa, e cada um recebe só os seus dados:
 * é por aqui que músicos e alunos abrem as partituras deles.
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/minhaconta")
@RequiredArgsConstructor
public class MinhaContaController {

    /** Consultas do usuário logado. */
    private final MinhaContaIService minhaContaService;

    /** Converte entidades em DTOs. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Dados da conta (login e perfil).
     * Rota: GET http://localhost:8080/minhaconta/conta
     * @return o {@link UsuarioGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/conta", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> conta() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(minhaContaService.minhaConta(), UsuarioGetResponseDto.class));
    }

    /**
     * Cadastro da pessoa ligada ao usuário (inclui instrumento e monitor, para o aluno).
     * Rota: GET http://localhost:8080/minhaconta/perfil
     * @return o {@link PessoaGetResponseDto} com status 200 (OK), ou 404 se o usuário não for uma pessoa.
     */
    @GetMapping(path = "/perfil", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> perfil() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(minhaContaService.meuPerfil(), PessoaGetResponseDto.class));
    }

    /**
     * Troca a própria senha. Os tokens antigos deixam de valer e a resposta traz um token novo.
     * Rota: PUT http://localhost:8080/minhaconta/senha
     * @param senhaPutRequestDto senha atual e nova senha.
     * @return o {@link TokenGetResponseDto} novo com status 200 (OK), ou 400 se a senha atual estiver errada.
     */
    @PutMapping(path = "/senha", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> alterarSenha(@Valid @RequestBody SenhaPutRequestDto senhaPutRequestDto) {
        return ResponseEntity.status(HttpStatus.OK).body(minhaContaService.alterarSenha(senhaPutRequestDto));
    }

    /**
     * Partes que o usuário pode abrir (do naipe, liberadas para estudo, ou todas para maestro e administração).
     * Rota: GET http://localhost:8080/minhaconta/partes
     * @return lista de {@link ParteInstrumentalGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/partes", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> partes() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(minhaContaService.minhasPartes(), ParteInstrumentalGetResponseDto.class));
    }

    /**
     * Abre o PDF de uma das partes do usuário.
     * Rota: GET http://localhost:8080/minhaconta/downloadparte/{id}
     * @param id identificador da parte.
     * @return o PDF com status 200 (OK); 403 se a parte não for do usuário; 404 se não houver PDF.
     */
    @GetMapping(path = "/downloadparte/{id}")
    public ResponseEntity<Resource> baixarParte(@PathVariable("id") Long id) {
        Resource pdf = minhaContaService.baixarMinhaParte(id);
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + pdf.getFilename() + "\"")
                .body(pdf);
    }

    /**
     * Apresentações do usuário (as que foi escalado, para músico e monitor; as próximas, para os demais).
     * Rota: GET http://localhost:8080/minhaconta/apresentacoes
     * @return lista de {@link ApresentacaoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/apresentacoes", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> apresentacoes() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(minhaContaService.minhasApresentacoes(), ApresentacaoGetResponseDto.class));
    }

    /**
     * Materiais que o usuário recebeu.
     * Rota: GET http://localhost:8080/minhaconta/entregasmaterial
     * @return lista de {@link EntregaMaterialGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/entregasmaterial", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> entregasMaterial() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(minhaContaService.minhasEntregasMaterial(), EntregaMaterialGetResponseDto.class));
    }

    /**
     * Peças de farda que o usuário recebeu.
     * Rota: GET http://localhost:8080/minhaconta/entregasfarda
     * @return lista de {@link EntregaFardaGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/entregasfarda", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> entregasFarda() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(minhaContaService.minhasEntregasFarda(), EntregaFardaGetResponseDto.class));
    }

    /**
     * Alunos acompanhados pelo monitor logado.
     * Rota: GET http://localhost:8080/minhaconta/alunos
     * @return lista de {@link PessoaGetResponseDto} com status 200 (OK), ou 403 se o usuário não for monitor.
     */
    @GetMapping(path = "/alunos", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> alunos() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(minhaContaService.meusAlunos(), PessoaGetResponseDto.class));
    }

    /**
     * Músicos e monitores do mesmo naipe do monitor logado.
     * Rota: GET http://localhost:8080/minhaconta/musicosdonaipe
     * @return lista de {@link PessoaGetResponseDto} com status 200 (OK), ou 403 se o usuário não for monitor.
     */
    @GetMapping(path = "/musicosdonaipe", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> musicosDoNaipe() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(minhaContaService.musicosDoMeuNaipe(), PessoaGetResponseDto.class));
    }

    /**
     * Próximas aulas: as do monitor que acompanha o aluno, ou as do próprio monitor.
     * Rota: GET http://localhost:8080/minhaconta/aulas
     * @return lista de {@link AulaGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/aulas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> aulas() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(minhaContaService.minhasAulas(), AulaGetResponseDto.class));
    }
}
