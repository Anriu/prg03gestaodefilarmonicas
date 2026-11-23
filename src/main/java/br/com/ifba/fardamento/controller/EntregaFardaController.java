package br.com.ifba.fardamento.controller;

import br.com.ifba.fardamento.entity.EntregaFarda;
import br.com.ifba.fardamento.service.EntregaFardaIService;
import br.com.ifba.infrastructure.controller.GenericController;
import br.com.ifba.infrastructure.service.GenericService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

/**
 * Controller que intermedia as requisições e o Service de EntregaFarda.
 *
 * @author anriu
 */
@Controller
@RequiredArgsConstructor
public class EntregaFardaController extends GenericController<EntregaFarda> implements EntregaFardaIController {

    private final EntregaFardaIService entregaFardaService;

    @Override
    protected GenericService<EntregaFarda> getService() {
        return entregaFardaService;
    }

    @Override
    public List<EntregaFarda> findByMusico(Long musicoId) {
        return entregaFardaService.findByMusico(musicoId);
    }

    @Override
    public List<EntregaFarda> listarDevolucoesAtrasadas() {
        return entregaFardaService.listarDevolucoesAtrasadas();
    }
}
