package br.com.ifba.pessoa.repository;

import br.com.ifba.pessoa.entity.Aluno;
import br.com.ifba.pessoa.entity.MusicoBanda;
import br.com.ifba.pessoa.entity.Pessoa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository responsável pelas operações de CRUD de Pessoa.
 *
 * @author anriu
 */
@Repository
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {

    /**
     * @param monitorId ID do monitor.
     * @return alunos acompanhados pelo monitor, em ordem de nome.
     */
    @Query("select a from Aluno a where a.monitor.id = :monitorId order by a.nome")
    List<Aluno> findAlunosDoMonitor(@Param("monitorId") Long monitorId);

    /**
     * @param naipe naipe procurado (ignora maiúsculas).
     * @return músicos e monitores do naipe, em ordem de nome.
     */
    @Query("select m from MusicoBanda m where lower(m.naipe) = lower(:naipe) order by m.nome")
    List<MusicoBanda> findMusicosDoNaipe(@Param("naipe") String naipe);

    /**
     * @param prefixo começo da matrícula seguido de % (ex.: "2026F25%").
     * @return matrículas que começam com o prefixo.
     */
    @Query("select a.matricula from Aluno a where a.matricula like :prefixo")
    List<String> findMatriculasComPrefixo(@Param("prefixo") String prefixo);

    /**
     * @param matricula matrícula procurada.
     * @return {@code true} se outra pessoa já usa a matrícula.
     */
    @Query("select count(a) > 0 from Aluno a where a.matricula = :matricula")
    boolean existeMatricula(@Param("matricula") String matricula);

    /** @return pessoas sem matrícula, na ordem em que foram cadastradas. */
    @Query("select a from Aluno a where a.matricula is null or trim(a.matricula) = '' order by a.id")
    List<Aluno> findSemMatricula();

    // ------------------------------------------------------------------
    // Troca de tipo (Aluno, Musico, Monitor, Maestro)
    // Cada tipo tem uma tabela própria (herança JOINED). Trocar o tipo é criar ou
    // apagar a linha da tabela do tipo, mantendo o mesmo ID. O JPA não faz isso
    // sozinho, por isso as consultas abaixo são SQL nativo. O clearAutomatically
    // limpa o cache do Hibernate para a pessoa ser lida de novo já com o tipo novo.
    // ------------------------------------------------------------------

    /** @param id ID da pessoa que passa a ser músico. */
    @Modifying(clearAutomatically = true)
    @Query(value = "insert into tb_musico_banda (id) values (:id)", nativeQuery = true)
    void inserirMusico(@Param("id") Long id);

    /** @param id ID do músico que passa a ser monitor. */
    @Modifying(clearAutomatically = true)
    @Query(value = "insert into tb_monitor (id, bolsa) values (:id, 0)", nativeQuery = true)
    void inserirMonitor(@Param("id") Long id);

    /** @param id ID da pessoa que passa a ser maestro. */
    @Modifying(clearAutomatically = true)
    @Query(value = "insert into tb_maestro (id, salario) values (:id, 0)", nativeQuery = true)
    void inserirMaestro(@Param("id") Long id);

    /** @param id ID da pessoa que deixa de ser músico. */
    @Modifying(clearAutomatically = true)
    @Query(value = "delete from tb_musico_banda where id = :id", nativeQuery = true)
    void removerMusico(@Param("id") Long id);

    /** @param id ID da pessoa que deixa de ser monitor. */
    @Modifying(clearAutomatically = true)
    @Query(value = "delete from tb_monitor where id = :id", nativeQuery = true)
    void removerMonitor(@Param("id") Long id);

    /** @param id ID da pessoa que deixa de ser maestro. */
    @Modifying(clearAutomatically = true)
    @Query(value = "delete from tb_maestro where id = :id", nativeQuery = true)
    void removerMaestro(@Param("id") Long id);

    /**
     * Tira o monitor dos alunos que ele acompanhava (usado quando ele deixa de ser monitor).
     *
     * @param monitorId ID do monitor.
     */
    @Modifying(clearAutomatically = true)
    @Query(value = "update tb_aluno set monitor_id = null where monitor_id = :monitorId", nativeQuery = true)
    void soltarAlunosDoMonitor(@Param("monitorId") Long monitorId);

    /**
     * @param monitorId ID do monitor.
     * @return quantas aulas o monitor registrou.
     */
    @Query(value = "select count(*) from aulas where monitor_id = :monitorId", nativeQuery = true)
    long contarAulasDoMonitor(@Param("monitorId") Long monitorId);

    /**
     * Histórico que prende a pessoa ao tipo músico: entregas de material, entregas de
     * farda e apresentações em que foi escalada.
     *
     * @param musicoId ID do músico.
     * @return total de registros ligados ao músico.
     */
    @Query(value = "select (select count(*) from entregas_material where musico_id = :musicoId)"
            + " + (select count(*) from entregas_farda where musico_id = :musicoId)"
            + " + (select count(*) from apresentacao_musicos where musico_id = :musicoId)", nativeQuery = true)
    long contarHistoricoDoMusico(@Param("musicoId") Long musicoId);
}
