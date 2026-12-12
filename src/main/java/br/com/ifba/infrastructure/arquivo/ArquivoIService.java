package br.com.ifba.infrastructure.arquivo;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Contrato para guardar e ler os arquivos PDF enviados à API (partes e grades das partituras).
 *
 * @author anriu
 */
public interface ArquivoIService {

    /**
     * Salva um PDF no diretório de arquivos, substituindo o anterior de mesmo nome.
     *
     * @param arquivo     arquivo recebido na requisição (multipart).
     * @param nomeArquivo nome com que o arquivo será guardado (ex.: {@code parte-12.pdf}).
     * @return o nome do arquivo salvo, para ser gravado na entidade.
     * @throws BusinessException se o arquivo estiver vazio ou não for um PDF.
     */
    String salvarPdf(MultipartFile arquivo, String nomeArquivo);

    /**
     * Carrega um arquivo salvo.
     *
     * @param nomeArquivo nome do arquivo.
     * @return o arquivo, pronto para ser devolvido na resposta.
     * @throws NotFoundException se o nome for nulo ou o arquivo não existir.
     */
    Resource carregar(String nomeArquivo);

    /**
     * Remove um arquivo salvo. Não faz nada se o nome for nulo ou o arquivo não existir.
     *
     * @param nomeArquivo nome do arquivo.
     */
    void excluir(String nomeArquivo);
}
