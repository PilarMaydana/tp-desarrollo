package capitalhumano.features.candidato.dao;

import capitalhumano.features.candidato.model.Candidato;
import capitalhumano.features.candidato.model.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * DAO para el acceso a datos de la entidad {@link Candidato}.
 */
public interface CandidatoDAO extends JpaRepository<Candidato, Long> {

    /**
     * Busca candidatos activos aplicando filtros opcionales "contiene" (case-insensitive)
     * por apellido, nombre y número de candidato (CU 025 - Pasos 2 y 3).
     *
     * @param apellido     fragmento opcional del apellido
     * @param nombre       fragmento opcional del nombre
     * @param nroCandidato fragmento opcional del número de candidato
     * @return lista de candidatos activos coincidentes ordenados por apellido y nombre
     */
    @Query("SELECT c FROM Candidato c " +
           "WHERE c.eliminado = false " +
           "AND (:apellido IS NULL OR UPPER(c.apellido) LIKE CONCAT('%', UPPER(:apellido), '%')) " +
           "AND (:nombre IS NULL OR UPPER(c.nombre) LIKE CONCAT('%', UPPER(:nombre), '%')) " +
           "AND (:nroCandidato IS NULL OR UPPER(COALESCE(c.nroCandidato, '')) LIKE CONCAT('%', UPPER(:nroCandidato), '%')) " +
           "ORDER BY c.apellido ASC, c.nombre ASC, c.id ASC")
    List<Candidato> buscarActivosConFiltros(
            @Param("apellido") String apellido,
            @Param("nombre") String nombre,
            @Param("nroCandidato") String nroCandidato
    );

    /**
     * Obtiene todos los candidatos activos cuyos identificadores pertenecen a la colección dada.
     *
     * @param ids colección de IDs de candidatos
     * @return lista de candidatos activos encontrados
     */
    List<Candidato> findByIdInAndEliminadoFalse(Collection<Long> ids);

    /**
     * Busca un candidato por tipo y número de documento (CU 001).
     *
     * @param tipo         tipo de documento
     * @param nroDocumento número de documento
     * @return candidato encontrado o {@link Optional#empty()}
     */
    Optional<Candidato> findByTipoDocumentoAndNroDocumento(TipoDocumento tipo, String nroDocumento);

    /**
     * Busca un candidato por su número de candidato único (CU 006).
     *
     * @param nroCandidato identificador numérico de negocio del candidato
     * @return candidato encontrado o vacío
     */
    Optional<Candidato> findByNroCandidato(String nroCandidato);

    /**
     * Recupera en lote todos los candidatos cuyos números de documento figuren en la colección provista (CU 006).
     *
     * @param nrosDocumento colección de números de documento normalizados
     * @return lista de candidatos coincidentes
     */
    List<Candidato> findAllByNroDocumentoIn(Collection<String> nrosDocumento);

    /**
     * Obtiene todos los valores actuales de {@code nro_candidato} no nulos para calcular
     * de forma segura y portable el siguiente número correlativo {@code MAX + 1} (CU 006).
     *
     * @return listado de números de candidato registrados
     */
    @Query("SELECT c.nroCandidato FROM Candidato c WHERE c.nroCandidato IS NOT NULL")
    List<String> findAllNrosCandidato();
}
