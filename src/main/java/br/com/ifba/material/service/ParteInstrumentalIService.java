package br.com.ifba.material.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.material.entity.ParteInstrumental;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Interface de contrato para as regras de negócio de ParteInstrumental.
 *
 * @author anriu
 */
public interface ParteInstrumentalIService extends GenericService<ParteInstrumental> {

    /**
     * Lista as partes de uma partitura.
     *
     * @param partituraId ID da partitura.
     * @return partes, em ordem de voz.
     */
    List<ParteInstrumental> findByPartitura(Long partituraId);

    /**
     * Lista as partes destinadas a um naipe, de todas as partituras.
     *
     * @param naipe naipe (ex.: Clarinetes).
     * @return partes encontradas.
     */
    List<ParteInstrumental> findByNaipe(String naipe);

    /**
     * Salva uma parte vinculando a partitura informada pelo ID.
     *
     * @param parte       parte a salvar.
     * @param partituraId ID da partitura.
     * @return parte salva.
     */
    ParteInstrumental save(ParteInstrumental parte, Long partituraId);

    /**
     * Atualiza uma parte vinculando a partitura informada pelo ID. O PDF já enviado é mantido.
     *
     * @param parte       parte com o ID preenchido.
     * @param partituraId ID da partitura.
     * @return parte atualizada.
     */
    ParteInstrumental update(ParteInstrumental parte, Long partituraId);

    /**
     * Envia (ou substitui) o PDF da parte.
     *
     * @param id      ID da parte.
     * @param arquivo PDF recebido.
     * @return parte atualizada.
     * @throws NotFoundException se a parte não existir.
     * @throws BusinessException se o arquivo não for um PDF.
     */
    ParteInstrumental enviarArquivo(Long id, MultipartFile arquivo);

    /**
     * Carrega o PDF da parte.
     *
     * @param id ID da parte.
     * @return o arquivo.
     * @throws NotFoundException se a parte não existir ou ainda não tiver PDF.
     */
    Resource baixarArquivo(Long id);
}
