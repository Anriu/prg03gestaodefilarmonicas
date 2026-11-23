package br.com.ifba.material.controller;

import br.com.ifba.infrastructure.controller.GenericController;
import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.material.entity.Partitura;
import br.com.ifba.material.service.PartituraIService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * Controller que intermedia as requisições e o Service de Partitura.
 *
 * @author anriu
 */
@Controller
@RequiredArgsConstructor
public class PartituraController extends GenericController<Partitura> implements PartituraIController {

    private final PartituraIService partituraService;

    @Override
    protected GenericService<Partitura> getService() {
        return partituraService;
    }

    @Override
    public List<Partitura> findByNome(String nome) {
        return partituraService.findByNome(nome);
    }

    @Override
    public List<Partitura> findByCompositor(String compositor) {
        return partituraService.findByCompositor(compositor);
    }
}