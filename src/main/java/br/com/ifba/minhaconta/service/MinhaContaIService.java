package br.com.ifba.minhaconta.service;

import br.com.ifba.acessorio.entity.EntregaMaterial;
import br.com.ifba.apresentacao.entity.Apresentacao;
import br.com.ifba.escola.entity.Aula;
import br.com.ifba.fardamento.entity.EntregaFarda;
import br.com.ifba.infrastructure.exception.ForbiddenException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import br.com.ifba.material.entity.ParteInstrumental;
import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.pessoa.entity.MusicoBanda;
import br.com.ifba.pessoa.entity.Pessoa;
import br.com.ifba.usuario.dto.SenhaPutRequestDto;
import br.com.ifba.usuario.dto.TokenGetResponseDto;
import br.com.ifba.usuario.entity.Usuario;
import java.util.List;
import org.springframework.core.io.Resource;

/**
 * Contrato das consultas do próprio usuário logado ("minha conta").
 * Cada perfil vê só o que é dele: o músico, as partes do seu naipe; o aluno, as partes
 * liberadas para estudo; o monitor, os seus alunos.
 *
 * @author anriu
 */
public interface MinhaContaIService {

    /**
     * @return o usuário logado.
     */
    Usuario minhaConta();

    /**
     * @return a pessoa ligada ao usuário logado.
     * @throws NotFoundException se o usuário não estiver ligado a uma pessoa (ex.: administrador).
     */
    Pessoa meuPerfil();

    /**
     * Troca a senha do usuário logado. Os tokens antigos deixam de valer.
     *
     * @param dados senha atual e nova senha.
     * @return um token novo, para continuar conectado.
     */
    TokenGetResponseDto alterarSenha(SenhaPutRequestDto dados);

    /**
     * Partes que o usuário pode abrir: músico e monitor veem as do seu naipe, aluno vê as
     * liberadas para estudo, maestro e administração veem todas.
     *
     * @return partes disponíveis.
     */
    List<ParteInstrumental> minhasPartes();

    /**
     * Abre o PDF de uma parte, se o usuário puder vê-la.
     *
     * @param parteId ID da parte.
     * @return o PDF.
     * @throws ForbiddenException se a parte não estiver entre as do usuário.
     */
    Resource baixarMinhaParte(Long parteId);

    /**
     * Músico e monitor veem as apresentações em que foram escalados; os demais perfis
     * veem as próximas apresentações.
     *
     * @return apresentações.
     */
    List<Apresentacao> minhasApresentacoes();

    /**
     * @return materiais entregues ao usuário (vazio se ele não for músico).
     */
    List<EntregaMaterial> minhasEntregasMaterial();

    /**
     * @return entregas de farda feitas ao usuário (vazio se ele não for músico).
     */
    List<EntregaFarda> minhasEntregasFarda();

    /**
     * @return alunos acompanhados pelo monitor logado.
     * @throws ForbiddenException se o usuário não for monitor.
     */
    List<Aluno> meusAlunos();

    /**
     * @return músicos e monitores do mesmo naipe do monitor logado (para registrar entregas).
     * @throws ForbiddenException se o usuário não for monitor.
     */
    List<MusicoBanda> musicosDoMeuNaipe();

    /**
     * Próximas aulas do usuário: as do monitor que acompanha o aluno, ou as do próprio monitor.
     * Para os outros perfis a lista vem vazia.
     *
     * @return aulas de hoje em diante.
     */
    List<Aula> minhasAulas();
}
