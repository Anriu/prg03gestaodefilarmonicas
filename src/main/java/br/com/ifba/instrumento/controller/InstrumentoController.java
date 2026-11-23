package br.com.ifba.instrumento.controller;

import br.com.ifba.infrastructure.controller.GenericController;
import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.instrumento.entity.Instrumento;
import br.com.ifba.instrumento.service.InstrumentoIService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

/**
 * Controller responsável por intermediar as requisições
 * com as regras de negócio do Service de Instrumento.
 *
 * @author anriu
 */
@Controller
@RequiredArgsConstructor
public class InstrumentoController extends GenericController<Instrumento> implements InstrumentoIController {

    private final InstrumentoIService instrumentoService;

    @Override
    protected GenericService<Instrumento> getService() {
        return instrumentoService;
    }

    /**
     * Faltava na classe: a interface {@link InstrumentoIController} declara o
     * método, e sem ele o projeto não compilava.
     */
    @Override
    public List<Instrumento> listarDisponiveis() {
        return instrumentoService.listarDisponiveis();
    }

}
