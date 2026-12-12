package br.com.ifba.acessorio.service;

import br.com.ifba.acessorio.entity.EntregaMaterial;
import br.com.ifba.acessorio.entity.Material;
import br.com.ifba.acessorio.repository.EntregaMaterialRepository;
import br.com.ifba.acessorio.repository.MaterialRepository;
import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.pessoa.entity.MusicoBanda;
import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.pessoa.repository.PessoaRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de EntregaMaterial.
 * Toda entrega mexe no estoque do material: desconta ao registrar e devolve ao excluir.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class EntregaMaterialService extends GenericServiceImpl<EntregaMaterial> implements EntregaMaterialIService {

    /** Acesso ao banco das entregas. */
    private final EntregaMaterialRepository entregaRepository;
    /** Usado para buscar o músico pelo ID. */
    private final PessoaRepository pessoaRepository;
    /** Usado para buscar o material pelo ID. */
    private final MaterialRepository materialRepository;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<EntregaMaterial, Long> getRepository() {
        return entregaRepository;
    }

    /** Lista as entregas feitas ao músico informado. */
    @Override
    public List<EntregaMaterial> findByMusico(Long musicoId) {
        return entregaRepository.findByMusicoId(musicoId);
    }

    /** Resolve músico e material, desconta o estoque e salva a entrega. */
    @Override
    @Transactional
    public EntregaMaterial save(EntregaMaterial entrega, Long musicoId, Long materialId) {
        vincular(entrega, musicoId, materialId);
        baixarEstoque(entrega.getMaterial(), entrega.getQuantidade());
        return save(entrega);
    }

    /**
     * Devolve ao estoque a quantidade da entrega antiga, depois desconta a nova.
     * Assim a troca de quantidade ou de material fica certa no estoque.
     */
    @Override
    @Transactional
    public EntregaMaterial update(EntregaMaterial entrega, Long musicoId, Long materialId) {
        EntregaMaterial atual = findById(entrega.getId());
        devolverEstoque(atual.getMaterial(), atual.getQuantidade());
        vincular(entrega, musicoId, materialId);
        baixarEstoque(entrega.getMaterial(), entrega.getQuantidade());
        return update(entrega);
    }

    /** Exclui a entrega e devolve a quantidade ao estoque do material. */
    @Override
    @Transactional
    public void delete(EntregaMaterial entrega) {
        devolverEstoque(entrega.getMaterial(), entrega.getQuantidade());
        super.delete(entrega);
    }

    /**
     * Liga o músico e o material à entrega. Sem data informada, usa a de hoje.
     *
     * @param entrega    entrega a preencher.
     * @param musicoId   ID do músico.
     * @param materialId ID do material.
     */
    private void vincular(EntregaMaterial entrega, Long musicoId, Long materialId) {
        if (musicoId == null) {
            throw new BusinessException("A entrega precisa de um músico (musicoId).");
        }
        if (materialId == null) {
            throw new BusinessException("A entrega precisa de um material (materialId).");
        }
        Pessoa pessoa = buscarRelacionado(pessoaRepository, musicoId, "Músico");
        // Monitor também é MusicoBanda, então pode receber material.
        if (!(Hibernate.unproxy(pessoa) instanceof MusicoBanda musico)) {
            throw new BusinessException("A pessoa com ID " + musicoId + " não é um músico da banda.");
        }
        entrega.setMusico(musico);
        entrega.setMaterial(buscarRelacionado(materialRepository, materialId, "Material"));
        if (entrega.getDataEntrega() == null) {
            entrega.setDataEntrega(LocalDate.now());
        }
    }

    /**
     * Desconta a quantidade do estoque do material.
     *
     * @throws BusinessException se o estoque não for suficiente.
     */
    private void baixarEstoque(Material material, Integer quantidade) {
        int estoque = material.getQuantidadeEstoque() == null ? 0 : material.getQuantidadeEstoque();
        if (quantidade > estoque) {
            throw new BusinessException("Estoque insuficiente de " + material.getTipo()
                    + " (ID " + material.getId() + "): disponível " + estoque + ", pedido " + quantidade + ".");
        }
        material.setQuantidadeEstoque(estoque - quantidade);
    }

    /** Devolve a quantidade ao estoque do material. */
    private void devolverEstoque(Material material, Integer quantidade) {
        int estoque = material.getQuantidadeEstoque() == null ? 0 : material.getQuantidadeEstoque();
        material.setQuantidadeEstoque(estoque + quantidade);
    }
}
