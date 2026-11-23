package br.com.ifba.material.controller;

import br.com.ifba.infrastructure.controller.GenericController;
import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.material.entity.Estante;
import br.com.ifba.material.service.EstanteIService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * Controller que intermedia as requisições e o Service de Estante.
 *
 * @author anriu
 */
@Controller
@RequiredArgsConstructor
public class EstanteController extends GenericController<Estante> implements EstanteIController {

    private final EstanteIService estanteService;

    @Override
    protected GenericService<Estante> getService() {
        return estanteService;
    }

    @Override
    public List<Estante> findByModelo(String modelo) {
        return estanteService.findByModelo(modelo);
    }
}