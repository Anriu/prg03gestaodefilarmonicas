package br.com.ifba.instrumento.repository;

import br.com.ifba.instrumento.entity.Instrumento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository responsável pelas operações de CRUD de Instrumento no Supabase.
 *
 * @author anriu
 */
@Repository
public interface InstrumentoRepository extends JpaRepository<Instrumento, Long> {

    /**
     * Instrumentos que não estão alocados a nenhum aluno.
     *
     * <p>Substitui {@code findByAlunoIsNull()}: Instrumento não tem atributo
     * {@code aluno}, então essa query derivada impedia a aplicação de iniciar.
     * O vínculo fica em {@code Aluno.instrumento}.</p>
     *
     * @return instrumentos livres, ordenados por nome.
     */
    @Query("""
            select i from Instrumento i
            where not exists (select a.id from Aluno a where a.instrumento = i)
            order by i.nome
            """)
    List<Instrumento> listarDisponiveis();

    /**
     * @param id ID do instrumento.
     * @return {@code true} se algum aluno usa o instrumento.
     */
    @Query("select count(a) > 0 from Aluno a where a.instrumento.id = :id")
    boolean estaAlocadoAAluno(@Param("id") Long id);

    /**
     * @param id ID do instrumento.
     * @return {@code true} se alguma partitura referencia o instrumento.
     */
    @Query("select count(p) > 0 from Partitura p join p.instrumentos i where i.id = :id")
    boolean estaEmPartitura(@Param("id") Long id);

}
