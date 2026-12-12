package br.com.ifba.infrastructure.arquivo;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Guarda os PDFs numa pasta do servidor, definida em {@code arquivos.diretorio}
 * no application.properties. O banco guarda só o nome do arquivo.
 *
 * @author anriu
 */
@Service
public class ArquivoService implements ArquivoIService {

    /** Todo PDF começa com esses bytes; serve para recusar arquivos que só têm a extensão trocada. */
    private static final byte[] ASSINATURA_PDF = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    /** Pasta onde os arquivos ficam. */
    private final Path diretorio;

    /**
     * @param diretorio caminho da pasta de arquivos (padrão: {@code arquivos}, ao lado do projeto).
     */
    public ArquivoService(@Value("${arquivos.diretorio:arquivos}") String diretorio) {
        this.diretorio = Path.of(diretorio).toAbsolutePath().normalize();
    }

    /** Confere se o arquivo é PDF e grava na pasta configurada. */
    @Override
    public String salvarPdf(MultipartFile arquivo, String nomeArquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new BusinessException("Envie um arquivo PDF no campo \"arquivo\".");
        }
        try (InputStream entrada = arquivo.getInputStream()) {
            byte[] inicio = entrada.readNBytes(ASSINATURA_PDF.length);
            if (!Arrays.equals(inicio, ASSINATURA_PDF)) {
                throw new BusinessException("O arquivo enviado não é um PDF.");
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler o arquivo enviado.", e);
        }
        try (InputStream entrada = arquivo.getInputStream()) {
            Files.createDirectories(diretorio);
            Files.copy(entrada, caminho(nomeArquivo), StandardCopyOption.REPLACE_EXISTING);
            return nomeArquivo;
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível salvar o arquivo " + nomeArquivo + ".", e);
        }
    }

    /** Lê o PDF gravado na pasta configurada. */
    @Override
    public Resource carregar(String nomeArquivo) {
        if (nomeArquivo == null || !Files.exists(caminho(nomeArquivo))) {
            throw new NotFoundException("Nenhum PDF foi enviado para este registro.");
        }
        return new PathResource(caminho(nomeArquivo));
    }

    /** Apaga o PDF da pasta, se existir. */
    @Override
    public void excluir(String nomeArquivo) {
        if (nomeArquivo == null) {
            return;
        }
        try {
            Files.deleteIfExists(caminho(nomeArquivo));
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível excluir o arquivo " + nomeArquivo + ".", e);
        }
    }

    /**
     * Monta o caminho do arquivo dentro da pasta, sem deixar o nome sair dela (ex.: "../").
     *
     * @param nomeArquivo nome do arquivo.
     * @return caminho absoluto.
     */
    private Path caminho(String nomeArquivo) {
        Path destino = diretorio.resolve(nomeArquivo).normalize();
        if (!destino.startsWith(diretorio)) {
            throw new BusinessException("Nome de arquivo inválido.");
        }
        return destino;
    }
}
