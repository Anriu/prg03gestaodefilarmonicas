package br.com.ifba.opiniao.service;

import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.opiniao.dto.MediaRepertorioResponseDto;
import br.com.ifba.opiniao.entity.Opiniao;
import br.com.ifba.opiniao.entity.TipoOpiniao;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interface de contrato para as regras de negócio de Opiniao.
 *
 * @author anriu
 */
public interface OpiniaoIService extends GenericService<Opiniao> {

    /**
     * Grava a opinião enviada pelo aluno logado. Se for anônima, o autor não é gravado.
     *
     * @param opiniao     opinião a gravar.
     * @param partituraId música avaliada (avaliação de repertório).
     * @return opinião gravada.
     */
    Opiniao enviar(Opiniao opiniao, Long partituraId);

    /**
     * @return opiniões identificadas enviadas pelo aluno logado.
     */
    List<Opiniao> minhas();

    /**
     * Lista as opiniões que o usuário logado pode ler: todas para administração e maestro,
     * só as do próprio naipe para o monitor.
     *
     * @param tipo     filtro opcional por tipo.
     * @param pageable página e ordenação.
     * @return página de opiniões.
     */
    Page<Opiniao> listar(TipoOpiniao tipo, Pageable pageable);

    /**
     * Abre uma opinião, conferindo se o usuário logado pode lê-la.
     *
     * @param id ID da opinião.
     * @return a opinião.
     */
    Opiniao abrir(Long id);

    /**
     * Marca a opinião como lida (se ainda for nova).
     *
     * @param id ID da opinião.
     * @return a opinião atualizada.
     */
    Opiniao marcarComoLida(Long id);

    /**
     * Grava a resposta da equipe.
     *
     * @param id       ID da opinião.
     * @param resposta texto da resposta.
     * @return a opinião atualizada.
     */
    Opiniao responder(Long id, String resposta);

    /**
     * @return média das avaliações de cada música do repertório.
     */
    List<MediaRepertorioResponseDto> mediasDoRepertorio();
}
