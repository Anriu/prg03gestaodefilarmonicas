package br.com.ifba.teoria.service;

import br.com.ifba.escola.service.AcessoEscolaIService;
import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.ForbiddenException;
import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.teoria.dto.CorrecaoQuestaoResponseDto;
import br.com.ifba.teoria.dto.LicaoResumoResponseDto;
import br.com.ifba.teoria.dto.ProgressoLicaoResponseDto;
import br.com.ifba.teoria.dto.ResultadoExercicioResponseDto;
import br.com.ifba.teoria.entity.Licao;
import br.com.ifba.teoria.entity.Questao;
import br.com.ifba.teoria.entity.TentativaExercicio;
import br.com.ifba.teoria.repository.TentativaExercicioRepository;
import br.com.ifba.usuario.entity.Perfil;
import br.com.ifba.usuario.entity.Usuario;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementa a correção dos exercícios e o cálculo do progresso na trilha de teoria.
 * O gabarito só sai daqui depois que o aluno responde.
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TeoriaService implements TeoriaIService {

    /** Lições e questões. */
    private final LicaoIService licaoService;
    /** Acesso ao banco das tentativas. */
    private final TentativaExercicioRepository tentativaRepository;
    /** Regras de acesso da escola (usuário logado e alunos do monitor). */
    private final AcessoEscolaIService acessoEscola;
    /** Converte a lição no resumo usado no progresso. */
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Compara cada resposta com o gabarito, calcula a nota de 0 a 10 e grava a tentativa.
     */
    @Override
    @Transactional
    public ResultadoExercicioResponseDto responder(Long licaoId, List<Integer> respostas) {
        Aluno aluno = alunoLogado();
        Licao licao = licaoService.abrirPublicada(licaoId);
        List<Questao> questoes = licaoService.questoesDa(licaoId);
        if (questoes.isEmpty()) {
            throw new BusinessException("Esta lição ainda não tem exercício.");
        }
        if (respostas.size() != questoes.size()) {
            throw new BusinessException("O exercício tem " + questoes.size() + " questões e foram enviadas "
                    + respostas.size() + " respostas.");
        }
        List<CorrecaoQuestaoResponseDto> correcao = new ArrayList<>();
        int acertos = 0;
        for (int i = 0; i < questoes.size(); i++) {
            Questao questao = questoes.get(i);
            Integer dada = respostas.get(i);
            boolean acertou = questao.getRespostaCorreta().equals(dada);
            if (acertou) {
                acertos++;
            }
            correcao.add(new CorrecaoQuestaoResponseDto(questao.getId(), questao.getEnunciado(), dada,
                    questao.getRespostaCorreta(), acertou, questao.getExplicacao()));
        }
        double nota = Math.round(acertos * 100.0 / questoes.size()) / 10.0;

        TentativaExercicio tentativa = new TentativaExercicio();
        tentativa.setAluno(aluno);
        tentativa.setLicao(licao);
        tentativa.setDataHora(LocalDateTime.now());
        tentativa.setAcertos(acertos);
        tentativa.setTotalQuestoes(questoes.size());
        tentativa.setNota(nota);
        tentativaRepository.save(tentativa);

        return new ResultadoExercicioResponseDto(licaoId, acertos, questoes.size(), nota, correcao);
    }

    /** Calcula o progresso do aluno logado. */
    @Override
    public List<ProgressoLicaoResponseDto> meuProgresso() {
        return progresso(alunoLogado().getId());
    }

    /** Confere o acesso ao aluno e calcula o progresso dele. */
    @Override
    public List<ProgressoLicaoResponseDto> progressoDoAluno(Long alunoId) {
        Aluno aluno = acessoEscola.buscarAluno(alunoId);
        acessoEscola.conferirAcessoAoAluno(aluno);
        return progresso(alunoId);
    }

    /**
     * Junta as tentativas do aluno por lição: quantas fez, a melhor nota e a data da última.
     * Lições ainda não feitas aparecem com zero tentativas.
     */
    private List<ProgressoLicaoResponseDto> progresso(Long alunoId) {
        Map<Long, List<TentativaExercicio>> porLicao = tentativaRepository.findByAlunoIdOrderByDataHoraDesc(alunoId)
                .stream().collect(Collectors.groupingBy(t -> t.getLicao().getId()));
        List<ProgressoLicaoResponseDto> progresso = new ArrayList<>();
        for (Licao licao : licaoService.listarPublicadas()) {
            List<TentativaExercicio> tentativas = porLicao.getOrDefault(licao.getId(), List.of());
            Double melhor = tentativas.stream().map(TentativaExercicio::getNota).max(Comparator.naturalOrder()).orElse(null);
            LocalDateTime ultima = tentativas.isEmpty() ? null : tentativas.get(0).getDataHora();
            progresso.add(new ProgressoLicaoResponseDto(objectMapperUtil.map(licao, LicaoResumoResponseDto.class),
                    tentativas.size(), melhor, ultima));
        }
        return progresso;
    }

    /**
     * @return o aluno ligado ao usuário logado.
     * @throws ForbiddenException se o usuário logado não for aluno.
     */
    private Aluno alunoLogado() {
        Usuario usuario = acessoEscola.usuarioLogado();
        if (usuario.getPerfil() != Perfil.ALUNO || !(Hibernate.unproxy(usuario.getPessoa()) instanceof Aluno aluno)) {
            throw new ForbiddenException("Só alunos fazem os exercícios valendo nota.");
        }
        return aluno;
    }
}
