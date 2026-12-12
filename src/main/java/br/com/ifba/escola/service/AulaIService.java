package br.com.ifba.escola.service;

import br.com.ifba.escola.dto.PresencaPostRequestDto;
import br.com.ifba.escola.entity.Aula;
import br.com.ifba.escola.entity.Presenca;
import br.com.ifba.infrastructure.service.GenericService;
import java.util.List;

/**
 * Interface de contrato para as regras de negócio de Aula e da chamada.
 *
 * @author anriu
 */
public interface AulaIService extends GenericService<Aula> {

    /**
     * Abre uma aula, conferindo se o usuário logado pode vê-la.
     *
     * @param id ID da aula.
     * @return a aula.
     */
    Aula abrir(Long id);

    /**
     * @return aulas do monitor logado, da mais recente para a mais antiga.
     */
    List<Aula> minhas();

    /**
     * @param monitorId ID do monitor.
     * @return aulas do monitor de hoje em diante (usado na área do aluno).
     */
    List<Aula> proximasDoMonitor(Long monitorId);

    /**
     * Salva uma aula. Monitor cadastra sempre para si; a administração informa o monitor.
     *
     * @param aula      aula a salvar.
     * @param monitorId ID do monitor (usado só pela administração).
     * @return aula salva.
     */
    Aula save(Aula aula, Long monitorId);

    /**
     * Atualiza o plano da aula. Monitor só altera as próprias aulas e não pode trocar o monitor.
     *
     * @param aula      aula com o ID preenchido.
     * @param monitorId novo monitor (usado só pela administração; nulo mantém o atual).
     * @return aula atualizada.
     */
    Aula update(Aula aula, Long monitorId);

    /**
     * @param aulaId ID da aula.
     * @return chamada da aula, em ordem de nome.
     */
    List<Presenca> chamada(Long aulaId);

    /**
     * Registra ou corrige a chamada. Só entram alunos acompanhados pelo monitor da aula.
     *
     * @param aulaId    ID da aula.
     * @param presencas situação de cada aluno.
     * @return a chamada completa da aula depois da alteração.
     */
    List<Presenca> registrarChamada(Long aulaId, List<PresencaPostRequestDto> presencas);
}
