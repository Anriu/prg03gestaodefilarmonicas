package br.com.ifba.material.service;

import br.com.ifba.infrastructure.arquivo.ArquivoIService;
import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.material.entity.ParteInstrumental;
import br.com.ifba.material.repository.ParteInstrumentalRepository;
import br.com.ifba.material.repository.PartituraRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Classe que implementa as regras de negócio de ParteInstrumental.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class ParteInstrumentalService extends GenericServiceImpl<ParteInstrumental>
        implements ParteInstrumentalIService {

    /** Acesso ao banco das partes. */
    private final ParteInstrumentalRepository parteRepository;
    /** Usado para buscar a partitura pelo ID. */
    private final PartituraRepository partituraRepository;
    /** Guarda e lê os PDFs das partes. */
    private final ArquivoIService arquivoService;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<ParteInstrumental, Long> getRepository() {
        return parteRepository;
    }

    /** Lista as partes da partitura informada. */
    @Override
    public List<ParteInstrumental> findByPartitura(Long partituraId) {
        return parteRepository.findByPartituraIdOrderByVozAsc(partituraId);
    }

    /** Lista as partes do naipe informado. */
    @Override
    public List<ParteInstrumental> findByNaipe(String naipe) {
        return parteRepository.findByNaipeIgnoreCase(naipe);
    }

    /** Resolve a partitura pelo ID, valida as páginas e salva a parte. */
    @Override
    @Transactional
    public ParteInstrumental save(ParteInstrumental parte, Long partituraId) {
        vincular(parte, partituraId);
        return save(parte);
    }

    /**
     * Resolve a partitura pelo ID, valida as páginas e atualiza a parte. O PDF já enviado e a
     * liberação para os alunos não vêm no PUT, então são copiados do registro salvo.
     */
    @Override
    @Transactional
    public ParteInstrumental update(ParteInstrumental parte, Long partituraId) {
        vincular(parte, partituraId);
        if (parte.getId() != null) {
            parteRepository.findById(parte.getId()).ifPresent(atual -> {
                parte.setArquivo(atual.getArquivo());
                parte.setLiberadaParaAlunos(atual.getLiberadaParaAlunos());
            });
        }
        return update(parte);
    }

    /** Exclui a parte e apaga o PDF dela do disco. */
    @Override
    @Transactional
    public void delete(ParteInstrumental parte) {
        String arquivo = parte.getArquivo();
        super.delete(parte);
        parteRepository.flush();
        arquivoService.excluir(arquivo);
    }

    /** Marca a parte como liberada (ou não) para os alunos. */
    @Override
    @Transactional
    public ParteInstrumental liberarParaAlunos(Long id, boolean liberada) {
        ParteInstrumental parte = findById(id);
        parte.setLiberadaParaAlunos(liberada);
        return parte;
    }

    /** Salva o PDF como {@code parte-{id}.pdf} e grava o nome na parte. */
    @Override
    @Transactional
    public ParteInstrumental enviarArquivo(Long id, MultipartFile arquivo) {
        ParteInstrumental parte = findById(id);
        parte.setArquivo(arquivoService.salvarPdf(arquivo, "parte-" + id + ".pdf"));
        return parte;
    }

    /** Carrega o PDF da parte, se já tiver sido enviado. */
    @Override
    public Resource baixarArquivo(Long id) {
        return arquivoService.carregar(findById(id).getArquivo());
    }

    /**
     * Liga a parte à partitura e confere o intervalo de páginas.
     *
     * @param parte       parte a validar.
     * @param partituraId ID da partitura.
     */
    private void vincular(ParteInstrumental parte, Long partituraId) {
        if (partituraId == null) {
            throw new BusinessException("A parte precisa de uma partitura (partituraId).");
        }
        parte.setPartitura(buscarRelacionado(partituraRepository, partituraId, "Partitura"));
        if (parte.getPaginaInicial() != null && parte.getPaginaFinal() != null
                && parte.getPaginaFinal() < parte.getPaginaInicial()) {
            throw new BusinessException("A página final não pode ser menor que a página inicial.");
        }
    }
}
