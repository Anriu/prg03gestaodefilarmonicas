package br.com.ifba.acessorio.service;

import br.com.ifba.acessorio.entity.Material;
import br.com.ifba.acessorio.repository.MaterialRepository;
import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.service.GenericServiceImpl;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Classe que implementa as regras de negócio de Material.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class MaterialService extends GenericServiceImpl<Material> implements MaterialIService {

    /** Acesso ao banco dos materiais. */
    private final MaterialRepository repository;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Material, Long> getRepository() {
        return repository;
    }

    /** Lista os materiais do tipo informado. */
    @Override
    public List<Material> findByTipo(String tipo) {
        return repository.findByTipo(tipo);
    }

    /** Lista os materiais com estoque menor ou igual ao limite. */
    @Override
    public List<Material> listarEstoqueBaixo(Integer limite) {
        return repository.findByQuantidadeEstoqueLessThanEqualOrderByQuantidadeEstoqueAsc(limite);
    }

    /** Salva o material; sem quantidade informada, o estoque começa em 0. */
    @Override
    @Transactional
    public Material save(Material material) {
        if (material.getQuantidadeEstoque() == null) {
            material.setQuantidadeEstoque(0);
        }
        return super.save(material);
    }

    /**
     * Atualiza um material, sem permitir trocar o tipo (cada tipo fica numa tabela própria).
     * Sem quantidade informada, o estoque atual é mantido.
     *
     * @throws BusinessException se o tipo enviado for diferente do tipo salvo.
     */
    @Override
    @Transactional
    public Material update(Material material) {
        if (material.getId() != null) {
            repository.findById(material.getId()).ifPresent(atual -> {
                if (Hibernate.unproxy(atual).getClass() != material.getClass()) {
                    throw new BusinessException("Não é possível alterar o tipo do material (atual: "
                            + atual.getTipo() + "). Exclua e cadastre novamente.");
                }
                if (material.getQuantidadeEstoque() == null) {
                    material.setQuantidadeEstoque(atual.getQuantidadeEstoque());
                }
            });
        }
        return super.update(material);
    }
}
