package capitalhumano.features.cuestionario.gestor;

import capitalhumano.config.CuestionarioProperties;
import capitalhumano.features.candidato.model.Candidato;
import capitalhumano.features.competencia.model.Competencia;
import capitalhumano.features.cuestionario.dao.CuestionarioDAO;
import capitalhumano.features.cuestionario.dao.ResultadoDAO;
import capitalhumano.features.cuestionario.dto.BloqueCuestionarioDTO;
import capitalhumano.features.cuestionario.dto.CuestionarioIniciadoDTO;
import capitalhumano.features.cuestionario.dto.InstruccionesCuestionarioDTO;
import capitalhumano.features.cuestionario.dto.OpcionPreguntaCandidatoDTO;
import capitalhumano.features.cuestionario.dto.PreguntaAsignadaDTO;
import capitalhumano.features.cuestionario.dto.ResponderBloqueRequestDTO;
import capitalhumano.features.cuestionario.dto.ResponderBloqueResponseDTO;
import capitalhumano.features.cuestionario.dto.RespuestaItemDTO;
import capitalhumano.features.cuestionario.model.BloqueCuestionario;
import capitalhumano.features.cuestionario.model.Cuestionario;
import capitalhumano.features.cuestionario.model.EstadoCuestionario;
import capitalhumano.features.cuestionario.model.PreguntaAsignada;
import capitalhumano.features.cuestionario.model.RespuestaCandidato;
import capitalhumano.features.cuestionario.model.Resultado;
import capitalhumano.features.evaluacion.model.Evaluacion;
import capitalhumano.features.factor.dao.FactorDAO;
import capitalhumano.features.factor.model.Factor;
import capitalhumano.features.pregunta.model.OpcionRespuesta;
import capitalhumano.features.pregunta.model.Pregunta;
import capitalhumano.features.puesto.dao.PuestoDAO;
import capitalhumano.features.puesto.model.CaracteristicaPuesto;
import capitalhumano.features.puesto.model.Puesto;
import capitalhumano.shared.exception.RecursoNoEncontradoException;
import capitalhumano.shared.exception.ReglaNegocioException;
import capitalhumano.shared.exception.ValidacionException;
import capitalhumano.shared.security.ContextoSeguridad;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

/**
 * Gestor de lógica de negocio para {@link Cuestionario}.
 *
 * <p>Cubre tanto el soporte de generación de evaluaciones (CU 025: validación de suficiencia,
 * selección aleatoria de preguntas y armado de bloques) como la realización de cuestionarios
 * por parte de los candidatos (CU 026 Parte 1: instrucciones, validación de disponibilidad,
 * inicio y reingreso).</p>
 */
@Service
public class GestorCuestionario {

    private static final Logger log = LoggerFactory.getLogger(GestorCuestionario.class);

    private final FactorDAO factorDAO;
    private final CuestionarioDAO cuestionarioDAO;
    private final PuestoDAO puestoDAO;
    private final ResultadoDAO resultadoDAO;
    private final CalculadorResultadosCuestionario calculadorResultados;
    private final ContextoSeguridad contextoSeguridad;
    private final CuestionarioProperties properties;
    private final Clock clock;
    private final Random random;

    @Autowired
    public GestorCuestionario(FactorDAO factorDAO,
                              CuestionarioDAO cuestionarioDAO,
                              PuestoDAO puestoDAO,
                              ResultadoDAO resultadoDAO,
                              CalculadorResultadosCuestionario calculadorResultados,
                              ContextoSeguridad contextoSeguridad,
                              CuestionarioProperties properties,
                              Clock clock,
                              Random random) {
        this.factorDAO = factorDAO;
        this.cuestionarioDAO = cuestionarioDAO;
        this.puestoDAO = puestoDAO;
        this.resultadoDAO = resultadoDAO;
        this.calculadorResultados = calculadorResultados != null
                ? calculadorResultados
                : new CalculadorResultadosCuestionario();
        this.contextoSeguridad = contextoSeguridad;
        this.properties = properties;
        this.clock = clock;
        this.random = random;
    }

    /**
     * Constructor de compatibilidad para pruebas existentes de CU 026 Parte 1.
     */
    public GestorCuestionario(FactorDAO factorDAO,
                              CuestionarioDAO cuestionarioDAO,
                              PuestoDAO puestoDAO,
                              ContextoSeguridad contextoSeguridad,
                              CuestionarioProperties properties,
                              Clock clock,
                              Random random) {
        this(factorDAO, cuestionarioDAO, puestoDAO, null, new CalculadorResultadosCuestionario(),
                contextoSeguridad, properties, clock, random);
    }

    /**
     * Constructor auxiliar utilizado en pruebas unitarias enfocadas únicamente en los métodos de CU 025.
     *
     * @param factorDAO DAO de factores
     */
    public GestorCuestionario(FactorDAO factorDAO) {
        this(factorDAO, null, null, null, new CalculadorResultadosCuestionario(),
                null, new CuestionarioProperties(), Clock.systemDefaultZone(), new SecureRandom());
    }

    // =========================================================================
    // CU 026 (Parte 1): Instrucciones, disponibilidad, inicio y reingreso
    // =========================================================================

    /**
     * Obtiene las instrucciones y datos iniciales de un cuestionario del candidato actual
     * (CU 026 - Paso 1).
     *
     * <p>Aplica la validación de disponibilidad (persistiendo eventuales vencimientos 1.A / 1.B)
     * pero NO verifica ni incrementa la cantidad de accesos.</p>
     *
     * @param cuestionarioId identificador del cuestionario
     * @return DTO con las instrucciones y metadatos básicos del cuestionario
     * @throws RecursoNoEncontradoException si el cuestionario no existe o no pertenece al candidato actual
     * @throws ReglaNegocioException        si el cuestionario ya no está disponible o venció (1.A / 1.B)
     */
    @Transactional(noRollbackFor = ReglaNegocioException.class)
    public InstruccionesCuestionarioDTO obtenerInstrucciones(Long cuestionarioId) {
        Cuestionario cuestionario = obtenerCuestionarioDelCandidatoActual(cuestionarioId);
        LocalDateTime ahora = LocalDateTime.now(clock);

        validarDisponibilidad(cuestionario, false, ahora);

        Puesto puesto = resolverPuesto(cuestionario);
        String nombrePuesto = puesto != null ? puesto.getNombre() : null;
        Integer tiempoMaximoMinutos = resolverTiempoMaximoMinutos(cuestionario);

        return new InstruccionesCuestionarioDTO(
                cuestionario.getId(),
                cuestionario.getEstado(),
                nombrePuesto,
                tiempoMaximoMinutos,
                properties.getInstrucciones()
        );
    }

    /**
     * Inicia un cuestionario en estado {@link EstadoCuestionario#ACTIVO} o reingresa a uno
     * en estado {@link EstadoCuestionario#EN_PROCESO} (CU 026 - Pasos 2 a 4 y Flujo 1.C).
     *
     * <p>Al aceptar las instrucciones sobre un cuestionario en estado {@code ACTIVO}, selecciona
     * aleatoriamente por candidato {@code min(preguntasPorFactor, disponibles)} preguntas por cada
     * factor activo evaluable, arma los bloques y los persiste junto con {@code fechaInicio},
     * pasando el estado a {@code EN_PROCESO}. En reingresos ({@code EN_PROCESO}), conserva intactas
     * las preguntas y bloques ya persistidos.</p>
     *
     * @param cuestionarioId identificador del cuestionario
     * @return DTO con el estado, tiempo restante, total de bloques y el primer bloque pendiente
     * @throws RecursoNoEncontradoException si el cuestionario no existe o no pertenece al candidato actual
     * @throws ReglaNegocioException        si el cuestionario no está disponible, venció (1.A / 1.B),
     *                                      superó el límite de accesos o no tiene factores válidos
     */
    @Transactional(noRollbackFor = ReglaNegocioException.class)
    public CuestionarioIniciadoDTO iniciarCuestionario(Long cuestionarioId) {
        Cuestionario cuestionario = obtenerCuestionarioDelCandidatoActual(cuestionarioId);
        LocalDateTime ahora = LocalDateTime.now(clock);

        validarDisponibilidad(cuestionario, true, ahora);
        resolverTiempoMaximoMinutos(cuestionario);

        Cuestionario objetivo = cuestionario;
        cuestionario.iniciar(ahora, () -> {
            if (objetivo.getBloques() == null || objetivo.getBloques().isEmpty()) {
                armarBloquesSiFaltan(objetivo);
            }
        });

        Cuestionario guardado = cuestionarioDAO.saveAndFlush(cuestionario);
        if (guardado != null) {
            cuestionario = guardado;
        }
        log.info("Cuestionario ID {} en estado {} para candidato ID {} (acceso #{})",
                cuestionario.getId(),
                cuestionario.getEstado(),
                contextoSeguridad.obtenerCandidatoActual(),
                cuestionario.getCantidadAccesos());

        long segundosRestantes = cuestionario.calcularSegundosRestantes(ahora);

        List<BloqueCuestionario> bloques = obtenerBloquesOrdenados(cuestionario);

        BloqueCuestionario bloqueActual = bloques.stream()
                .filter(b -> !Boolean.TRUE.equals(b.getRespondido()))
                .findFirst()
                .orElseThrow(() -> new ReglaNegocioException(
                        "El cuestionario no posee bloques pendientes de responder."
                ));

        return new CuestionarioIniciadoDTO(
                cuestionario.getId(),
                cuestionario.getEstado(),
                cuestionario.getFechaInicio(),
                segundosRestantes,
                bloques.size(),
                aBloqueDTO(bloqueActual)
        );
    }

    /**
     * Valida la disponibilidad del cuestionario delegando en su estado actual (patrón State)
     * según las precondiciones y flujos alternativos 1.A y 1.B del CU 026.
     *
     * @param cuestionario           cuestionario a validar
     * @param verificarLimiteAccesos {@code true} para validar la regla de accesos máximos (en {@code iniciar})
     * @param ahora                  instante actual provisto por {@link Clock}
     * @throws ReglaNegocioException si el cuestionario no está disponible
     */
    void validarDisponibilidad(Cuestionario cuestionario, boolean verificarLimiteAccesos, LocalDateTime ahora) {
        cuestionario.obtenerEstado().validarDisponibilidad(
                cuestionario,
                ahora,
                properties.getMaxHorasEnEstadoActivo(),
                verificarLimiteAccesos,
                properties.getMaxAccesos(),
                c -> {
                    cuestionarioDAO.save(c);
                    log.info("Cuestionario ID {} cambió a estado {} al validar disponibilidad",
                            c.getId(), c.getEstado());
                }
        );
    }

    // =========================================================================
    // CU 026 (Parte 2): Responder bloques, avance y cálculo de resultados
    // =========================================================================

    /**
     * Registra las respuestas del candidato para el bloque actual del cuestionario, valida la
     * completitud del bloque (Flujo 6.A), avanza al siguiente bloque si corresponde (Flujo 8.A)
     * o calcula resultados y cierra el cuestionario en estado {@link EstadoCuestionario#COMPLETO}
     * si era el último bloque (CU 026 - Pasos 5 a 8).
     *
     * <p>La transacción aplica {@code noRollbackFor = ReglaNegocioException.class} para que la
     * transición a {@code INCOMPLETO} por tiempo agotado (Flujo 1.A) quede persistida; las demás
     * validaciones no mutan entidades antes de lanzar excepciones, garantizando atomicidad en el
     * guardado del bloque y el cierre.</p>
     *
     * @param cuestionarioId identificador del cuestionario
     * @param numeroBloque   número secuencial del bloque a responder (1..N)
     * @param request        respuestas enviadas por el candidato
     * @return DTO indicando avance al siguiente bloque o finalización exitosa (sin puntajes)
     * @throws RecursoNoEncontradoException si el cuestionario no existe/es ajeno o el bloque no existe
     * @throws ReglaNegocioException        si venció el tiempo, no está EN_PROCESO, el bloque no es el actual
     *                                      o ya fue respondido, o pregunta/opción no corresponde
     * @throws ValidacionException          si faltan preguntas por responder en el bloque (Flujo 6.A -> 400)
     */
    @Transactional(noRollbackFor = ReglaNegocioException.class)
    public ResponderBloqueResponseDTO responderBloque(Long cuestionarioId,
                                                      Integer numeroBloque,
                                                      ResponderBloqueRequestDTO request) {
        Cuestionario cuestionario = obtenerCuestionarioDelCandidatoActual(cuestionarioId);
        LocalDateTime ahora = LocalDateTime.now(clock);

        // 1. Validación de disponibilidad (reutiliza Parte 1, sin incrementar ni validar accesos)
        validarDisponibilidad(cuestionario, false, ahora);

        // 2. Delegación en el estado actual (solo EN_PROCESO permite responder bloques)
        cuestionario.responderBloque(ahora);

        // 3. El bloque debe existir (404) y ser el bloque actual pendiente (422)
        List<BloqueCuestionario> bloquesOrdenados = obtenerBloquesOrdenados(cuestionario);
        BloqueCuestionario bloqueSolicitado = obtenerBloquePendienteParaResponder(
                cuestionarioId, bloquesOrdenados, numeroBloque);

        // 4-5. Validar pertenencia de preguntas/opciones y completitud del bloque (Flujo 6.A)
        List<PreguntaAsignada> preguntasDelBloque = bloqueSolicitado.getPreguntasAsignadas().stream()
                .sorted(Comparator.comparing(PreguntaAsignada::getNroOrden, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        Map<Long, OpcionRespuesta> opcionesElegidasPorPreguntaId = validarYMapearRespuestasBloque(
                numeroBloque, preguntasDelBloque, request);

        // 6. Paso 7: guardar respuestas del bloque y marcar bloque como completado
        aplicarRespuestasAlBloque(cuestionario, bloqueSolicitado, preguntasDelBloque, opcionesElegidasPorPreguntaId, ahora);

        // 7. Verificar si quedan más bloques (Flujo 8.A) o es el último bloque (Paso 8)
        Optional<BloqueCuestionario> bloqueSiguienteOpt = bloquesOrdenados.stream()
                .filter(b -> !Boolean.TRUE.equals(b.getRespondido()))
                .findFirst();

        if (bloqueSiguienteOpt.isPresent()) {
            resolverTiempoMaximoMinutos(cuestionario);
            long segundosRestantes = cuestionario.calcularSegundosRestantes(ahora);
            cuestionario.setTiempoRestanteSegundos((int) segundosRestantes);
            cuestionarioDAO.save(cuestionario);

            BloqueCuestionario siguiente = bloqueSiguienteOpt.get();
            log.info("Bloque {} del cuestionario ID {} guardado; avanza al bloque {}",
                    numeroBloque, cuestionario.getId(), siguiente.getNroBloque());
            return ResponderBloqueResponseDTO.siguienteBloque(aBloqueDTO(siguiente), segundosRestantes);
        }

        // Paso 8: último bloque -> calcular y guardar resultados, cerrar cuestionario en estado COMPLETO
        return finalizarYCalcularResultado(cuestionario, ahora);
    }

    // =========================================================================
    // CU 025: Validación de competencias, sorteo de preguntas y armado
    // =========================================================================

    /**
     * Identifica las competencias requeridas por el puesto que NO pueden ser evaluadas
     * (Flujo alternativo 9.A del CU 025).
     *
     * <p>Una competencia es evaluable si está activa ({@code eliminado = false}) y posee al menos
     * un factor activo ({@code eliminado = false}) que cumpla {@link Factor#tieneMinimoDosPreguntas()}.</p>
     *
     * @param puesto puesto con sus características y competencias cargadas
     * @return lista con los nombres exactos de todas las competencias no evaluables (vacía si todas son válidas)
     */
    public List<String> obtenerCompetenciasNoEvaluables(Puesto puesto) {
        List<CaracteristicaPuesto> caracteristicas = puesto.getCaracteristicas();
        if (caracteristicas == null || caracteristicas.isEmpty()) {
            return List.of();
        }

        List<Long> competenciaIdsActivas = extraerCompetenciaIdsActivas(puesto);

        Map<Long, List<Factor>> factoresPorCompetencia = cargarFactoresActivosPorCompetencia(competenciaIdsActivas);

        List<String> noEvaluables = new ArrayList<>();
        for (CaracteristicaPuesto caracteristica : caracteristicas) {
            Competencia competencia = caracteristica.getCompetencia();
            if (competencia == null) {
                continue;
            }
            if (Boolean.TRUE.equals(competencia.getEliminado())) {
                noEvaluables.add(competencia.getNombre());
                continue;
            }

            List<Factor> factoresActivos = factoresPorCompetencia.getOrDefault(competencia.getId(), List.of());
            boolean tieneAlMenosUnFactorValido = factoresActivos.stream()
                    .filter(f -> !Boolean.TRUE.equals(f.getEliminado()))
                    .anyMatch(Factor::tieneMinimoDosPreguntas);

            if (!tieneAlMenosUnFactorValido) {
                noEvaluables.add(competencia.getNombre());
            }
        }

        return noEvaluables;
    }

    /**
     * Selecciona aleatoriamente {@code min(preguntasPorFactor, disponibles)} preguntas activas por
     * cada factor activo evaluable (con al menos 2 preguntas activas) perteneciente a las competencias
     * requeridas por el puesto, mezclando el resultado final.
     *
     * @param puesto puesto a evaluar con sus características y competencias cargadas
     * @return lista mezclada de preguntas seleccionadas para conformar un cuestionario
     */
    public List<Pregunta> seleccionarPreguntas(Puesto puesto) {
        int preguntasPorFactor = properties.getPreguntasPorFactor();
        if (preguntasPorFactor < 2) {
            throw new IllegalStateException("La cantidad de preguntas por factor debe ser como mínimo 2.");
        }

        List<Long> competenciaIds = extraerCompetenciaIdsActivas(puesto);

        if (competenciaIds.isEmpty()) {
            return List.of();
        }

        Map<Long, List<Factor>> factoresPorCompetencia = cargarFactoresActivosPorCompetencia(competenciaIds);
        List<Pregunta> seleccionadas = new ArrayList<>();

        for (Long competenciaId : competenciaIds) {
            List<Factor> factores = factoresPorCompetencia.getOrDefault(competenciaId, List.of());
            for (Factor factor : factores) {
                if (Boolean.TRUE.equals(factor.getEliminado()) || !factor.tieneMinimoDosPreguntas()) {
                    continue;
                }
                List<Pregunta> poolFactor = new ArrayList<>(factor.getPreguntasActivas());
                poolFactor.sort(Comparator.comparing(Pregunta::getId, Comparator.nullsLast(Comparator.naturalOrder())));
                Collections.shuffle(poolFactor, random);
                int cantidadAElegir = Math.min(preguntasPorFactor, poolFactor.size());
                seleccionadas.addAll(poolFactor.subList(0, cantidadAElegir));
            }
        }

        Collections.shuffle(seleccionadas, random);
        return seleccionadas;
    }

    /**
     * Construye un {@link Cuestionario} en estado {@link EstadoCuestionario#ACTIVO} con los parámetros
     * de configuración compartidos de la evaluación (puesto, competencias y factores implícitos en el puesto),
     * sin elegir preguntas ni armar bloques aún (la selección aleatoria se ejecuta en CU 026 paso 3).
     *
     * @param evaluacion  evaluación padre
     * @param candidato   candidato al que se asigna el cuestionario
     * @param claveAcceso clave aleatoria de acceso de 8 caracteres
     * @param ahora       marca temporal consistente de creación
     * @return cuestionario inicializado en estado {@code ACTIVO} listo para persistir
     */
    public Cuestionario construirCuestionario(Evaluacion evaluacion,
                                              Candidato candidato,
                                              String claveAcceso,
                                              LocalDateTime ahora) {
        Cuestionario cuestionario = new Cuestionario();
        cuestionario.setEvaluacion(evaluacion);
        cuestionario.setPuesto(evaluacion.getPuesto());
        cuestionario.setCandidato(candidato);
        cuestionario.setClaveAcceso(claveAcceso);
        cuestionario.setEstado(EstadoCuestionario.ACTIVO);
        cuestionario.setCantidadAccesos(0);
        cuestionario.setFechaCreacion(ahora);
        cuestionario.setFechaCambioEstado(ahora);
        cuestionario.setFechaInicio(null);
        cuestionario.setFechaUltimoIngreso(null);
        cuestionario.setFechaFinalizacion(null);
        cuestionario.setTiempoMaximoMinutos(evaluacion.getTiempoMaximoMinutos());
        cuestionario.setCantidadPreguntasPorBloque(evaluacion.getCantidadPreguntasPorBloque());
        cuestionario.setTiempoRestanteSegundos(evaluacion.getTiempoMaximoMinutos() * 60);
        cuestionario.setUltimoBloqueRespondido(null);
        cuestionario.setEliminado(false);

        return cuestionario;
    }

    // =========================================================================
    // Helpers privados
    // =========================================================================

    private List<BloqueCuestionario> obtenerBloquesOrdenados(Cuestionario cuestionario) {
        return cuestionario.getBloques().stream()
                .sorted(Comparator.comparing(BloqueCuestionario::getNroBloque, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    private BloqueCuestionario obtenerBloquePendienteParaResponder(Long cuestionarioId,
                                                                   List<BloqueCuestionario> bloquesOrdenados,
                                                                   Integer numeroBloque) {
        BloqueCuestionario bloqueSolicitado = bloquesOrdenados.stream()
                .filter(b -> Objects.equals(b.getNroBloque(), numeroBloque))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El bloque " + numeroBloque + " del cuestionario " + cuestionarioId + " no existe."
                ));

        if (Boolean.TRUE.equals(bloqueSolicitado.getRespondido())) {
            throw new ReglaNegocioException(
                    "El bloque " + numeroBloque + " ya fue respondido anteriormente."
            );
        }

        BloqueCuestionario bloqueActual = bloquesOrdenados.stream()
                .filter(b -> !Boolean.TRUE.equals(b.getRespondido()))
                .findFirst()
                .orElseThrow(() -> new ReglaNegocioException(
                        "El cuestionario no posee bloques pendientes de responder."
                ));

        if (!Objects.equals(bloqueActual.getNroBloque(), numeroBloque)) {
            throw new ReglaNegocioException(
                    "El bloque " + numeroBloque + " no es el bloque actual pendiente de responder (bloque actual: "
                            + bloqueActual.getNroBloque() + ")."
            );
        }

        return bloqueSolicitado;
    }

    private Map<Long, OpcionRespuesta> validarYMapearRespuestasBloque(Integer numeroBloque,
                                                                       List<PreguntaAsignada> preguntasDelBloque,
                                                                       ResponderBloqueRequestDTO request) {
        Map<Long, PreguntaAsignada> preguntasPorId = new LinkedHashMap<>();
        for (PreguntaAsignada pa : preguntasDelBloque) {
            preguntasPorId.put(pa.getId(), pa);
        }

        List<RespuestaItemDTO> itemsEnviados = (request != null && request.respuestas() != null)
                ? request.respuestas()
                : List.of();

        Set<Long> preguntasProcesadas = new HashSet<>();
        Map<Long, OpcionRespuesta> opcionesElegidasPorPreguntaId = new LinkedHashMap<>();

        for (RespuestaItemDTO item : itemsEnviados) {
            if (item == null || item.preguntaAsignadaId() == null) {
                throw new ReglaNegocioException("Cada respuesta debe indicar una preguntaAsignadaId válida.");
            }
            Long preguntaAsignadaId = item.preguntaAsignadaId();
            if (!preguntasProcesadas.add(preguntaAsignadaId)) {
                throw new ReglaNegocioException(
                        "La pregunta asignada " + preguntaAsignadaId + " fue enviada más de una vez."
                );
            }

            PreguntaAsignada preguntaAsignada = preguntasPorId.get(preguntaAsignadaId);
            if (preguntaAsignada == null) {
                throw new ReglaNegocioException(
                        "La pregunta asignada " + preguntaAsignadaId + " no pertenece al bloque " + numeroBloque + "."
                );
            }

            if (item.opcionId() != null) {
                OpcionRespuesta opcionElegida = buscarOpcionDePregunta(preguntaAsignada, item.opcionId())
                        .orElseThrow(() -> new ReglaNegocioException(
                                "La opción de respuesta " + item.opcionId()
                                        + " no pertenece a la pregunta asignada " + preguntaAsignadaId + "."
                        ));
                opcionesElegidasPorPreguntaId.put(preguntaAsignadaId, opcionElegida);
            }
        }

        List<ValidacionException.DetalleError> faltantes = new ArrayList<>();
        for (PreguntaAsignada pa : preguntasDelBloque) {
            if (!opcionesElegidasPorPreguntaId.containsKey(pa.getId())) {
                faltantes.add(new ValidacionException.DetalleError(
                        String.valueOf(pa.getId()),
                        "Debe responder la pregunta N.° " + pa.getNroOrden()
                                + " (preguntaAsignadaId: " + pa.getId() + ")."
                ));
            }
        }

        if (!faltantes.isEmpty()) {
            throw new ValidacionException(
                    "Debe responder todas las preguntas del bloque antes de continuar.",
                    faltantes
            );
        }

        return opcionesElegidasPorPreguntaId;
    }

    private void aplicarRespuestasAlBloque(Cuestionario cuestionario,
                                           BloqueCuestionario bloqueSolicitado,
                                           List<PreguntaAsignada> preguntasDelBloque,
                                           Map<Long, OpcionRespuesta> opcionesElegidasPorPreguntaId,
                                           LocalDateTime ahora) {
        for (PreguntaAsignada pa : preguntasDelBloque) {
            OpcionRespuesta opcionElegida = opcionesElegidasPorPreguntaId.get(pa.getId());
            if (pa.getRespuestaCandidato() != null) {
                pa.getRespuestaCandidato().setOpcionElegida(opcionElegida);
                pa.getRespuestaCandidato().setFechaRespuesta(ahora);
            } else {
                pa.setRespuestaCandidato(new RespuestaCandidato(pa, opcionElegida, ahora));
            }
        }
        bloqueSolicitado.setRespondido(Boolean.TRUE);
        bloqueSolicitado.setFechaRespuesta(ahora);
        cuestionario.setUltimoBloqueRespondido(bloqueSolicitado.getNroBloque());
    }

    private ResponderBloqueResponseDTO finalizarYCalcularResultado(Cuestionario cuestionario, LocalDateTime ahora) {
        Puesto puestoConCaracteristicas = resolverPuestoConCaracteristicas(cuestionario);
        Resultado resultado = calculadorResultados.calcular(cuestionario, puestoConCaracteristicas, ahora);

        cuestionario.finalizar(ahora);

        cuestionarioDAO.save(cuestionario);
        if (resultadoDAO != null) {
            resultadoDAO.save(resultado);
        }

        log.info("Cuestionario ID {} completado con éxito por candidato ID {}; resultado persistido.",
                cuestionario.getId(), contextoSeguridad.obtenerCandidatoActual());
        return ResponderBloqueResponseDTO.cuestionarioCompletado();
    }

    private List<Long> extraerCompetenciaIdsActivas(Puesto puesto) {
        List<CaracteristicaPuesto> caracteristicas = puesto.getCaracteristicas();
        if (caracteristicas == null || caracteristicas.isEmpty()) {
            return List.of();
        }
        return caracteristicas.stream()
                .map(CaracteristicaPuesto::getCompetencia)
                .filter(c -> c != null && !Boolean.TRUE.equals(c.getEliminado()) && c.getId() != null)
                .map(Competencia::getId)
                .distinct()
                .toList();
    }

    private Cuestionario obtenerCuestionarioDelCandidatoActual(Long cuestionarioId) {
        Long candidatoActualId = contextoSeguridad.obtenerCandidatoActual();
        return cuestionarioDAO.findByIdAndCandidatoIdConPuesto(cuestionarioId, candidatoActualId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cuestionario", cuestionarioId));
    }

    private void armarBloquesSiFaltan(Cuestionario cuestionario) {
        Puesto puestoConCaracteristicas = resolverPuestoConCaracteristicas(cuestionario);
        if (puestoConCaracteristicas == null || puestoConCaracteristicas.getId() == null) {
            throw new ReglaNegocioException(
                    "El cuestionario no tiene un puesto asociado con competencias evaluables."
            );
        }

        List<Pregunta> seleccionadas = seleccionarPreguntas(puestoConCaracteristicas);
        if (seleccionadas.isEmpty()) {
            throw new ReglaNegocioException(
                    "No existen factores válidos con al menos dos preguntas activas para armar el cuestionario."
            );
        }

        Integer preguntasPorBloque = cuestionario.getCantidadPreguntasPorBloque();
        if (preguntasPorBloque == null && cuestionario.getEvaluacion() != null) {
            preguntasPorBloque = cuestionario.getEvaluacion().getCantidadPreguntasPorBloque();
            cuestionario.setCantidadPreguntasPorBloque(preguntasPorBloque);
        }
        if (preguntasPorBloque == null || preguntasPorBloque <= 0) {
            throw new ReglaNegocioException(
                    "La cantidad de preguntas por bloque del cuestionario debe ser mayor a cero."
            );
        }

        cuestionario.armarBloques(seleccionadas);
    }

    private Puesto resolverPuesto(Cuestionario cuestionario) {
        if (cuestionario.getPuesto() != null) {
            return cuestionario.getPuesto();
        }
        return cuestionario.getEvaluacion() != null ? cuestionario.getEvaluacion().getPuesto() : null;
    }

    private Puesto resolverPuestoConCaracteristicas(Cuestionario cuestionario) {
        Puesto puesto = resolverPuesto(cuestionario);
        if (puesto == null || puesto.getId() == null) {
            return puesto;
        }
        if ((puesto.getCaracteristicas() == null || puesto.getCaracteristicas().isEmpty()) && puestoDAO != null) {
            return puestoDAO.findByIdActivaConCaracteristicas(puesto.getId()).orElse(puesto);
        }
        return puesto;
    }

    private Optional<OpcionRespuesta> buscarOpcionDePregunta(PreguntaAsignada preguntaAsignada, Long opcionId) {
        Pregunta pregunta = preguntaAsignada.getPregunta();
        if (pregunta == null || pregunta.getOpciones() == null) {
            return Optional.empty();
        }
        return pregunta.getOpciones().stream()
                .filter(op -> Objects.equals(op.getId(), opcionId))
                .findFirst();
    }

    private int resolverTiempoMaximoMinutos(Cuestionario cuestionario) {
        Integer tiempoMax = cuestionario.obtenerTiempoMaximoMinutosEfectivo();
        if (tiempoMax != null) {
            return tiempoMax;
        }
        throw new ReglaNegocioException("El cuestionario no posee un tiempo máximo configurado.");
    }

    private BloqueCuestionarioDTO aBloqueDTO(BloqueCuestionario bloque) {
        List<PreguntaAsignadaDTO> preguntasDTO = bloque.getPreguntasAsignadas().stream()
                .sorted(Comparator.comparing(PreguntaAsignada::getNroOrden, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::aPreguntaAsignadaDTO)
                .toList();

        return new BloqueCuestionarioDTO(
                bloque.getId(),
                bloque.getNroBloque(),
                Boolean.TRUE.equals(bloque.getRespondido()),
                preguntasDTO
        );
    }

    private PreguntaAsignadaDTO aPreguntaAsignadaDTO(PreguntaAsignada preguntaAsignada) {
        Pregunta pregunta = preguntaAsignada.getPregunta();
        List<OpcionPreguntaCandidatoDTO> opcionesDTO = pregunta.getOpciones().stream()
                .sorted(Comparator.comparing(OpcionRespuesta::getNroOrden, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::aOpcionCandidatoDTO)
                .toList();

        RespuestaCandidato respuesta = preguntaAsignada.getRespuestaCandidato();
        Long respuestaOpcionId = (respuesta != null && respuesta.getOpcionElegida() != null)
                ? respuesta.getOpcionElegida().getId()
                : null;

        return new PreguntaAsignadaDTO(
                preguntaAsignada.getId(),
                preguntaAsignada.getNroOrden(),
                pregunta.getEnunciado(),
                opcionesDTO,
                respuestaOpcionId
        );
    }

    private OpcionPreguntaCandidatoDTO aOpcionCandidatoDTO(OpcionRespuesta opcion) {
        String descripcion = (opcion.getDescripcion() != null && !opcion.getDescripcion().isBlank())
                ? opcion.getDescripcion()
                : opcion.getNombre();
        return new OpcionPreguntaCandidatoDTO(
                opcion.getId(),
                opcion.getNroOrden(),
                descripcion
        );
    }

    private Map<Long, List<Factor>> cargarFactoresActivosPorCompetencia(List<Long> competenciaIds) {
        if (competenciaIds.isEmpty()) {
            return Map.of();
        }
        List<Factor> factores = factorDAO.findActivosConPreguntasByCompetenciaIdIn(competenciaIds);
        Map<Long, List<Factor>> agrupados = new LinkedHashMap<>();
        for (Factor factor : factores) {
            if (factor.getCompetencia() != null && factor.getCompetencia().getId() != null) {
                agrupados.computeIfAbsent(factor.getCompetencia().getId(), k -> new ArrayList<>()).add(factor);
            }
        }
        return agrupados;
    }
}
