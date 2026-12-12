package br.com.ifba.material.service;

import br.com.ifba.infrastructure.arquivo.ArquivoIService;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.material.entity.ParteInstrumental;
import br.com.ifba.material.entity.Partitura;
import br.com.ifba.material.entity.TipoMusica;
import br.com.ifba.material.repository.PartituraRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Classe que implementa as regras de negócio de Partitura.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class PartituraService extends GenericServiceImpl<Partitura> implements PartituraIService {

    /** Acesso ao banco das partituras. */
    private final PartituraRepository partituraRepository;
    /** Guarda e lê os PDFs da grade e das partes. */
    private final ArquivoIService arquivoService;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Partitura, Long> getRepository() {
        return partituraRepository;
    }

    /** Busca partituras cujo nome contém o trecho informado. */
    @Override
    public List<Partitura> findByNome(String nome) {
        return partituraRepository.findByNomeContainingIgnoreCase(nome);
    }

    /** Busca partituras cujo compositor contém o trecho informado. */
    @Override
    public List<Partitura> findByCompositor(String compositor) {
        return partituraRepository.findByCompositorContainingIgnoreCase(compositor);
    }

    /** Lista as partituras do formato informado. */
    @Override
    public List<Partitura> findByTipo(TipoMusica tipo) {
        return partituraRepository.findByTipo(tipo);
    }

    /**
     * Atualiza os dados da partitura. A grade já enviada e as partes cadastradas não vêm
     * no corpo do PUT, então são copiadas do registro salvo para não se perderem.
     */
    @Override
    @Transactional
    public Partitura update(Partitura partitura) {
        if (partitura.getId() != null) {
            partituraRepository.findById(partitura.getId()).ifPresent(atual -> {
                partitura.setGradeMaestro(atual.getGradeMaestro());
                partitura.setPartes(atual.getPartes());
            });
        }
        return super.update(partitura);
    }

    /**
     * Exclui a partitura e as partes dela (cascade) e depois apaga os PDFs do disco.
     * Se a partitura estiver no repertório de alguma apresentação, o banco recusa (409).
     */
    @Override
    @Transactional
    public void delete(Partitura partitura) {
        List<String> arquivos = partitura.getPartes().stream().map(ParteInstrumental::getArquivo).toList();
        String grade = partitura.getGradeMaestro();
        super.delete(partitura);
        partituraRepository.flush();
        arquivoService.excluir(grade);
        arquivos.forEach(arquivoService::excluir);
    }

    /** Salva o PDF como {@code partitura-{id}-grade.pdf} e grava o nome na partitura. */
    @Override
    @Transactional
    public Partitura enviarGrade(Long id, MultipartFile arquivo) {
        Partitura partitura = findById(id);
        partitura.setGradeMaestro(arquivoService.salvarPdf(arquivo, "partitura-" + id + "-grade.pdf"));
        return partitura;
    }

    /** Carrega o PDF da grade, se já tiver sido enviado. */
    @Override
    public Resource baixarGrade(Long id) {
        return arquivoService.carregar(findById(id).getGradeMaestro());
    }
}
