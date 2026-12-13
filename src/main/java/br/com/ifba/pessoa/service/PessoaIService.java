package br.com.ifba.pessoa.service;

import br.com.ifba.infrastructure.service.GenericService;
import br.com.ifba.pessoa.entity.Pessoa;

/**
 * Interface de contrato para as regras de negócio de Pessoa.
 *
 * @author anriu
 */
public interface PessoaIService extends GenericService<Pessoa> {

    /**
     * Salva uma pessoa vinculando o instrumento e o monitor informados pelos IDs.
     *
     * @param pessoa        pessoa a salvar.
     * @param instrumentoId ID do instrumento; {@code null} para nenhum.
     * @param monitorId     ID do monitor; {@code null} para nenhum.
     * @return pessoa salva.
     */
    Pessoa save(Pessoa pessoa, Long instrumentoId, Long monitorId);

    /**
     * Atualiza uma pessoa vinculando o instrumento e o monitor informados pelos IDs.
     *
     * @param pessoa        pessoa com o ID preenchido.
     * @param instrumentoId ID do instrumento; {@code null} para nenhum.
     * @param monitorId     ID do monitor; {@code null} para nenhum.
     * @return pessoa atualizada.
     */
    Pessoa update(Pessoa pessoa, Long instrumentoId, Long monitorId);

    /**
     * Gera matrícula para as pessoas que ainda não têm (cadastros antigos).
     * Usa o ano de entrada da pessoa ou, se não houver, o ano atual.
     *
     * @return quantas matrículas foram geradas.
     */
    int gerarMatriculasFaltantes();
}
