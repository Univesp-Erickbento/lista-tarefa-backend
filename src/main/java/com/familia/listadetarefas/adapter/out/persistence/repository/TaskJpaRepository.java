package com.familia.listadetarefas.adapter.out.persistence.repository;

import com.familia.listadetarefas.adapter.out.persistence.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface TaskJpaRepository extends JpaRepository<TaskEntity, UUID> {

    /**
     * SQL nativo de propósito: no Postgres, o padrão "(:p IS NULL OR coluna = :p)" costuma
     * falhar quando o parâmetro é nulo ("could not determine data type of parameter") ou
     * quando a coluna é um ENUM nativo ("operator does not exist: task_status = character
     * varying"). O CAST explícito resolve os dois casos. status vai como texto.
     */
    @Query(value = """
        SELECT t.*
        FROM tasks t
        WHERE t.family_id = :familyId
          AND (CAST(:assignedToId AS uuid) IS NULL OR t.assigned_to_id = CAST(:assignedToId AS uuid))
          AND (CAST(:status AS text) IS NULL OR CAST(t.status AS text) = CAST(:status AS text))
          AND (CAST(:inicio AS timestamptz) IS NULL OR t.horario >= CAST(:inicio AS timestamptz))
          AND (CAST(:fim AS timestamptz) IS NULL OR t.horario < CAST(:fim AS timestamptz))
        ORDER BY t.horario ASC
        """, nativeQuery = true)
    List<TaskEntity> buscarComFiltros(
            @Param("familyId") UUID familyId,
            @Param("assignedToId") UUID assignedToId,
            @Param("status") String status,
            @Param("inicio") OffsetDateTime inicio,
            @Param("fim") OffsetDateTime fim
    );

    @Query("""
        SELECT t FROM TaskEntity t
        WHERE t.assignedTo.id = :userId
          AND t.horario >= :desde
        ORDER BY t.avaliadoEm DESC
        """)
    List<TaskEntity> historicoDoUsuario(@Param("userId") UUID userId, @Param("desde") OffsetDateTime desde);

    boolean existsByRecurrenceKey(String recurrenceKey);
}
