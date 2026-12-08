package br.com.ifba.material.service;

import br.com.ifba.infrastructure.service.GenericServiceImpl;
import br.com.ifba.material.entity.Estante;
import br.com.ifba.material.repository.EstanteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Classe que implementa as regras de negócio de Estante.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class EstanteService extends GenericServiceImpl<Estante> implements EstanteIService {

    /** Acesso ao banco das estantes. */
    private final EstanteRepository estanteRepository;

    /** @return repositório usado pelo CRUD genérico. */
    @Override
    protected JpaRepository<Estante, Long> getRepository() {
        return estanteRepository;
    }

    /** Busca estantes cujo modelo contém o trecho informado. */
    @Override
    public List<Estante> findByModelo(String modelo) {
        return estanteRepository.findByModeloContainingIgnoreCase(modelo);
    }
}