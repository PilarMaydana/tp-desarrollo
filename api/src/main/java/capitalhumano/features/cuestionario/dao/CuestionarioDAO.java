package capitalhumano.features.cuestionario.dao;

import capitalhumano.features.candidato.model.Candidato;
import capitalhumano.features.cuestionario.model.Cuestionario;
import capitalhumano.features.cuestionario.model.EstadoCuestionario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * DAO para el acceso a datos de la entidad {@link Cuestionario}.
 */
public interface CuestionarioDAO extends JpaRepository<Cuestionario, Long> {

    /**
     * Busca cuestionarios no eliminados de los candidatos indicados cuyo estado esté incluido
     * en la colección de estados especificada (ej. ACTIVO, EN_PROCESO).
     *
     * @param candidatoIds identificadores de los candidatos a verificar
     * @param estados      estados a filtrar
     * @return lista de cuestionarios coincidentes con su candidato cargado
     */
    @Query("SELECT c FROM Cuestionario c " +
           "JOIN FETCH c.candidato cand " +
           "WHERE cand.id IN :candidatoIds " +
           "AND c.estado IN :estados " +
           "AND c.eliminado = false " +
           "ORDER BY cand.apellido ASC, cand.nombre ASC")
    List<Cuestionario> findActivosByCandidatoIdInAndEstadoIn(
            @Param("candidatoIds") Collection<Long> candidatoIds,
            @Param("estados") Collection<EstadoCuestionario> estados
    );

    /**
     * Busca un cuestionario no eliminado por su ID verificando que pertenezca al candidato indicado,
     * cargando su puesto y evaluación asociados.
     *
     * @param id          identificador del cuestionario
     * @param candidatoId identificador del candidato dueño del cuestionario
     * @return cuestionario encontrado o vacío si no existe o pertenece a otro candidato
     */
    @Query("SELECT c FROM Cuestionario c " +
           "LEFT JOIN FETCH c.puesto p " +
           "LEFT JOIN FETCH c.evaluacion e " +
           "LEFT JOIN FETCH e.puesto ep " +
           "WHERE c.id = :id " +
           "AND c.candidato.id = :candidatoId " +
           "AND c.eliminado = false")
    Optional<Cuestionario> findByIdAndCandidatoIdConPuesto(
            @Param("id") Long id,
            @Param("candidatoId") Long candidatoId
    );

    /**
     * Obtiene todos los cuestionarios no eliminados de las evaluaciones indicadas con su
     * candidato y evaluación precargados en una sola consulta (evita N+1 en CU 028).
     *
     * @param evaluacionIds identificadores de las evaluaciones incluidas en el reporte
     * @return lista de cuestionarios con candidato y evaluación cargados
     */
    @Query("SELECT c FROM Cuestionario c " +
           "JOIN FETCH c.candidato cand " +
           "JOIN FETCH c.evaluacion ev " +
           "WHERE ev.id IN :evaluacionIds " +
           "AND c.eliminado = false " +
           "ORDER BY c.id ASC")
    List<Cuestionario> findByEvaluacionIdInConCandidatoYEvaluacion(
            @Param("evaluacionIds") Collection<Long> evaluacionIds
    );

    /**
     * Busca un cuestionario perteneciente al candidato indicado, con estado dentro de la lista
     * de estados válidos y cuya clave de acceso coincida con la provista (CU 001).
     *
     * @param candidato   candidato asociado al cuestionario
     * @param estados     lista de estados válidos (ej. ACTIVO, EN_PROCESO)
     * @param claveAcceso clave de acceso al cuestionario
     * @return cuestionario encontrado o {@link Optional#empty()}
     */
    Optional<Cuestionario> findByCandidatoAndEstadoInAndClaveAcceso(
            Candidato candidato,
            List<EstadoCuestionario> estados,
            String claveAcceso
    );

    /**
     * Busca cualquier cuestionario del candidato cuya clave de acceso coincida.
     *
     * @param candidato   candidato asociado al cuestionario
     * @param claveAcceso clave de acceso al cuestionario
     * @return cuestionario encontrado o {@link Optional#empty()}
     */
    Optional<Cuestionario> findByCandidatoAndClaveAcceso(
            Candidato candidato,
            String claveAcceso
    );
}
