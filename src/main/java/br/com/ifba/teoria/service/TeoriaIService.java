package br.com.ifba.teoria.service;

import br.com.ifba.teoria.dto.ProgressoLicaoResponseDto;
import br.com.ifba.teoria.dto.ResultadoExercicioResponseDto;
import java.util.List;

/**
 * Exercícios e progresso dos alunos na trilha de teoria musical.
 *
 * @author anriu
 */
public interface TeoriaIService {

    /**
     * Corrige as respostas do aluno logado, grava a tentativa e devolve o resultado.
     *
     * @param licaoId    ID da lição (publicada).
     * @param respostas  alternativa escolhida em cada questão, na ordem; {@code null} para em branco.
     * @return nota e correção de cada questão.
     */
    ResultadoExercicioResponseDto responder(Long licaoId, List<Integer> respostas);

    /**
     * @return progresso do aluno logado em cada lição publicada.
     */
    List<ProgressoLicaoResponseDto> meuProgresso();

    /**
     * Progresso de um aluno, para a equipe. O monitor só vê os alunos que acompanha.
     *
     * @param alunoId ID do aluno.
     * @return progresso do aluno em cada lição publicada.
     */
    List<ProgressoLicaoResponseDto> progressoDoAluno(Long alunoId);
}
