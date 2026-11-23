package br.com.ifba.pessoa.controller;

import br.com.ifba.infrastructure.controller.GenericController;
import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.pessoa.service.PessoaIService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

/**
 * Controller responsável por intermediar as requisições
 * e as regras de negócio do Service de Pessoa.
 *
 * @author anriu
 */

@Controller
@RequiredArgsConstructor
public class PessoaController extends GenericController<Pessoa> implements PessoaIController {

    private final PessoaIService pessoaService;

    @Override
    protected GenericService<Pessoa> getService() {
        return pessoaService;
    }

}
