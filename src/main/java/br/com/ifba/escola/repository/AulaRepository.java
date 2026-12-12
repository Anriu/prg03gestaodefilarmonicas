package br.com.ifba.escola.repository;

import br.com.ifba.escola.entity.Aula;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository responsável pelas operações de CRUD de Aula.
 *
 * @author anriu
 */
@Repository
public interface AulaRepository extends JpaRepository<Aula, Long> {

    /**
     * @param monitorId ID do monitor.
     * @return aulas do monitor, da mais recente para a mais antiga.
     */
    List<Aula> findByMonitorIdOrderByDataDescHorarioInicioDesc(Long monitorId);

    /**
     * @param monitorId ID do monitor.
     * @param data      data de referência.
     * @return aulas do monitor a partir da data, da mais próxima para a mais distante.
     */
    List<Aula> findByMonitorIdAndDataGreaterThanEqualOrderByDataAscHorarioInicioAsc(Long monitorId, LocalDate data);
}
