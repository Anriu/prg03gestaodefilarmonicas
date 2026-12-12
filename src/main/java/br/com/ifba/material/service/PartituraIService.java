package br.com.ifba.material.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.material.entity.Partitura;
import br.com.ifba.material.entity.TipoMusica;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Interface de contrato para as regras de negócio de Partitura.
 *
 * @author anriu
 */
public interface PartituraIService extends GenericService<Partitura> {

    /**
     * Busca partituras pelo nome.
     *
     * @param nome trecho do nome.
     * @return partituras encontradas.
     */
    List<Partitura> findByNome(String nome);

    /**
     * Busca partituras pelo compositor.
     *
     * @param compositor trecho do nome do compositor.
     * @return partituras encontradas.
     */
    List<Partitura> findByCompositor(String compositor);

    /**
     * Lista as partituras de um formato.
     *
     * @param tipo formato da obra.
     * @return partituras encontradas.
     */
    List<Partitura> findByTipo(TipoMusica tipo);

    /**
     * Envia (ou substitui) o PDF da grade do maestro.
     *
     * @param id      ID da partitura.
     * @param arquivo PDF recebido.
     * @return partitura atualizada.
     * @throws NotFoundException se a partitura não existir.
     * @throws BusinessException se o arquivo não for um PDF.
     */
    Partitura enviarGrade(Long id, MultipartFile arquivo);

    /**
     * Carrega o PDF da grade do maestro.
     *
     * @param id ID da partitura.
     * @return o arquivo.
     * @throws NotFoundException se a partitura não existir ou ainda não tiver grade.
     */
    Resource baixarGrade(Long id);
}
