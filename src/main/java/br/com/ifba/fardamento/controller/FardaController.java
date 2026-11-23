package br.com.ifba.fardamento.controller;

import br.com.ifba.fardamento.entity.Farda;
import br.com.ifba.fardamento.entity.TipoFarda;
import br.com.ifba.fardamento.service.FardaIService;
import br.com.ifba.infrastructure.controller.GenericController;
import br.com.ifba.infrastructure.service.GenericService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

/**
 * Controller que intermedia as requisições e o Service de Farda.
 *
 * @author anriu
 */
@Controller
@RequiredArgsConstructor
public class FardaController extends GenericController<Farda> implements FardaIController {

    private final FardaIService fardaService;

    @Override
    protected GenericService<Farda> getService() {
        return fardaService;
    }

    @Override
    public List<Farda> findByTipoFarda(TipoFarda tipoFarda) {
        return fardaService.findByTipoFarda(tipoFarda);
    }

    @Override
    public List<Farda> findByNome(String nome) {
        return fardaService.findByNome(nome);
    }
}
