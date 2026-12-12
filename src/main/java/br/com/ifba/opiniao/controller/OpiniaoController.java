package br.com.ifba.opiniao.controller;

import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.opiniao.dto.OpiniaoGetResponseDto;
import br.com.ifba.opiniao.dto.OpiniaoPostRequestDto;
import br.com.ifba.opiniao.dto.RespostaOpiniaoPutRequestDto;
import br.com.ifba.opiniao.entity.Opiniao;
import br.com.ifba.opiniao.entity.TipoOpiniao;
import br.com.ifba.opiniao.service.OpiniaoIService;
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
 * com as regras de negócio do Service de Opiniao.
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/opinioes")
@RequiredArgsConstructor
public class OpiniaoController {

    /** Regras de negócio de Opiniao. */
    private final OpiniaoIService opiniaoService;

    /** Converte entidades em DTOs e vice-versa. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista as opiniões que o usuário pode ler (monitor vê só as do seu naipe).
     * Rota: GET http://localhost:8080/opinioes/findall (aceita ?tipo=SUGESTAO&page=0&size=10&sort=dataEnvio,desc)
     * @param tipo     filtro opcional por tipo.
     * @param pageable página, quantidade de registros por página e ordenação, lidos da URL.
     * @return {@link Page} de {@link OpiniaoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<OpiniaoGetResponseDto>> findAll(@RequestParam(name = "tipo", required = false) TipoOpiniao tipo,
                                                               Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(this.opiniaoService.listar(tipo, pageable).map(c -> objectMapperUtil.
                        map(c, OpiniaoGetResponseDto.class)));
    }

    /**
     * Busca uma opinião pelo ID.
     * Rota: GET http://localhost:8080/opinioes/findbyid/{id}
     * @param id identificador informado na URL.
     * @return o {@link OpiniaoGetResponseDto} com status 200 (OK), 403 se for de outro naipe ou 404 se não existir.
     */
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(this.opiniaoService.abrir(id), OpiniaoGetResponseDto.class));
    }

    /**
     * Média das avaliações de cada música do repertório.
     * Rota: GET http://localhost:8080/opinioes/mediasrepertorio
     * @return lista de médias com status 200 (OK).
     */
    @GetMapping(path = "/mediasrepertorio", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> mediasRepertorio() {
        return ResponseEntity.status(HttpStatus.OK).body(this.opiniaoService.mediasDoRepertorio());
    }

    /**
     * O aluno logado envia uma opinião.
     * Rota: POST http://localhost:8080/opinioes/enviar
     * @param opiniaoPostRequestDto dados recebidos no corpo da requisição (JSON).
     * @return o {@link OpiniaoGetResponseDto} gravado com status 201 (Created).
     */
    @PostMapping(path = "/enviar", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> enviar(@Valid @RequestBody OpiniaoPostRequestDto opiniaoPostRequestDto) {
        Opiniao opiniao = objectMapperUtil.map(opiniaoPostRequestDto, Opiniao.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(
                        opiniaoService.enviar(opiniao, opiniaoPostRequestDto.getPartituraId()),
                        OpiniaoGetResponseDto.class));
    }

    /**
     * Opiniões identificadas que o aluno logado enviou (as anônimas não aparecem, porque não guardam autor).
     * Rota: GET http://localhost:8080/opinioes/minhas
     * @return lista de {@link OpiniaoGetResponseDto} com status 200 (OK).
     */
    @GetMapping(path = "/minhas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> minhas() {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(this.opiniaoService.minhas(), OpiniaoGetResponseDto.class));
    }

    /**
     * Marca a opinião como lida.
     * Rota: PUT http://localhost:8080/opinioes/marcarlida/{id}
     * @param id identificador da opinião.
     * @return o {@link OpiniaoGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/marcarlida/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> marcarLida(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(this.opiniaoService.marcarComoLida(id), OpiniaoGetResponseDto.class));
    }

    /**
     * Responde uma opinião.
     * Rota: PUT http://localhost:8080/opinioes/responder/{id}
     * @param id                           identificador da opinião.
     * @param respostaOpiniaoPutRequestDto texto da resposta.
     * @return o {@link OpiniaoGetResponseDto} atualizado com status 200 (OK).
     */
    @PutMapping(path = "/responder/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> responder(@PathVariable("id") Long id,
                                       @Valid @RequestBody RespostaOpiniaoPutRequestDto respostaOpiniaoPutRequestDto) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(
                        this.opiniaoService.responder(id, respostaOpiniaoPutRequestDto.getResposta()),
                        OpiniaoGetResponseDto.class));
    }

    /**
     * Deleta uma opinião (só administração).
     * Rota: DELETE http://localhost:8080/opinioes/delete/{id}
     * @param id identificador informado na URL.
     * @return status 200 (OK), ou 404 (Not Found) se não existir.
     */
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        this.opiniaoService.delete(this.opiniaoService.findById(id));
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
