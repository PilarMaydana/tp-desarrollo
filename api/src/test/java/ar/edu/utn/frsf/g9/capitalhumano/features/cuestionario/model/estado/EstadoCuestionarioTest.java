package ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.estado;

import ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.Cuestionario;
import ar.edu.utn.frsf.g9.capitalhumano.shared.exception.ReglaNegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests unitarios JUnit 5 del patrón State para {@link EstadoCuestionario}:
 * cubre el mapeo bidireccional {@code enum <-> estado} y la matriz completa
 * de transiciones válidas e inválidas (5 estados x 4 operaciones = 20 casos).
 */
class EstadoCuestionarioTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 11, 20, 15, 30, 0);

    @Test
    @DisplayName("Mapeo bidireccional enum <-> clase de estado cubre todos los valores")
    void mapeoEnumYClaseDeEstado() {
        assertThat(EstadoCuestionario.desde(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.ACTIVO))
                .isInstanceOf(Activo.class)
                .extracting(EstadoCuestionario::aEnum)
                .isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.ACTIVO);

        assertThat(EstadoCuestionario.desde(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.EN_PROCESO))
                .isInstanceOf(EnProceso.class)
                .extracting(EstadoCuestionario::aEnum)
                .isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.EN_PROCESO);

        assertThat(EstadoCuestionario.desde(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.COMPLETO))
                .isInstanceOf(Completo.class)
                .extracting(EstadoCuestionario::aEnum)
                .isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.COMPLETO);

        assertThat(EstadoCuestionario.desde(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.INCOMPLETO))
                .isInstanceOf(Incompleto.class)
                .extracting(EstadoCuestionario::aEnum)
                .isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.INCOMPLETO);

        assertThat(EstadoCuestionario.desde(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.SIN_CONTESTAR))
                .isInstanceOf(SinContestar.class)
                .extracting(EstadoCuestionario::aEnum)
                .isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.SIN_CONTESTAR);

        assertThatThrownBy(() -> EstadoCuestionario.desde(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Nested
    @DisplayName("Estado Activo")
    class ActivoTests {

        @Test
        @DisplayName("iniciar (válida): pasa a EN_PROCESO, ejecuta preparador y actualiza marcas e ingresos")
        void iniciar_pasaAEnProceso() {
            Cuestionario c = crearCuestionario(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.ACTIVO);
            AtomicBoolean preparadorEjecutado = new AtomicBoolean(false);

            c.iniciar(AHORA, () -> preparadorEjecutado.set(true));

            assertThat(preparadorEjecutado).isTrue();
            assertThat(c.getEstado()).isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.EN_PROCESO);
            assertThat(c.obtenerEstado()).isInstanceOf(EnProceso.class);
            assertThat(c.getCantidadAccesos()).isEqualTo(1);
            assertThat(c.getFechaInicio()).isEqualTo(AHORA);
            assertThat(c.getFechaUltimoIngreso()).isEqualTo(AHORA);
            assertThat(c.getFechaCambioEstado()).isEqualTo(AHORA);
            assertThat(c.getTiempoRestanteSegundos()).isEqualTo(3600);
        }

        @Test
        @DisplayName("vencer (válida): pasa a SIN_CONTESTAR y actualiza fechaCambioEstado")
        void vencer_pasaASinContestar() {
            Cuestionario c = crearCuestionario(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.ACTIVO);

            c.vencer(AHORA);

            assertThat(c.getEstado()).isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.SIN_CONTESTAR);
            assertThat(c.obtenerEstado()).isInstanceOf(SinContestar.class);
            assertThat(c.getFechaCambioEstado()).isEqualTo(AHORA);
        }

        @Test
        @DisplayName("responderBloque (inválida): lanza ReglaNegocioException (422) sin cambiar estado")
        void responderBloque_lanza422() {
            Cuestionario c = crearCuestionario(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.ACTIVO);

            assertThatThrownBy(() -> c.responderBloque(AHORA))
                    .isInstanceOf(ReglaNegocioException.class);
            assertThat(c.getEstado()).isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.ACTIVO);
        }

        @Test
        @DisplayName("finalizar (inválida): lanza ReglaNegocioException (422) sin cambiar estado")
        void finalizar_lanza422() {
            Cuestionario c = crearCuestionario(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.ACTIVO);

            assertThatThrownBy(() -> c.finalizar(AHORA))
                    .isInstanceOf(ReglaNegocioException.class);
            assertThat(c.getEstado()).isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.ACTIVO);
        }
    }

    @Nested
    @DisplayName("Estado EnProceso")
    class EnProcesoTests {

        @Test
        @DisplayName("iniciar (válida - reingreso 1.C): permanece en EN_PROCESO, NO ejecuta preparador y conserva fechaInicio")
        void iniciar_reingresoConservaFechaInicioYNoRegenera() {
            LocalDateTime inicioOriginal = AHORA.minusMinutes(15);
            Cuestionario c = crearCuestionario(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.EN_PROCESO);
            c.setFechaInicio(inicioOriginal);
            c.setCantidadAccesos(1);
            AtomicBoolean preparadorEjecutado = new AtomicBoolean(false);

            c.iniciar(AHORA, () -> preparadorEjecutado.set(true));

            assertThat(preparadorEjecutado).isFalse();
            assertThat(c.getEstado()).isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.EN_PROCESO);
            assertThat(c.obtenerEstado()).isInstanceOf(EnProceso.class);
            assertThat(c.getCantidadAccesos()).isEqualTo(2);
            assertThat(c.getFechaInicio()).isEqualTo(inicioOriginal);
            assertThat(c.getFechaUltimoIngreso()).isEqualTo(AHORA);
            assertThat(c.getTiempoRestanteSegundos()).isEqualTo(45 * 60);
        }

        @Test
        @DisplayName("responderBloque (válida): ejecuta acción y permanece en EN_PROCESO")
        void responderBloque_permaneceEnProceso() {
            Cuestionario c = crearCuestionario(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.EN_PROCESO);
            AtomicBoolean accionEjecutada = new AtomicBoolean(false);

            c.responderBloque(AHORA, () -> accionEjecutada.set(true));

            assertThat(accionEjecutada).isTrue();
            assertThat(c.getEstado()).isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.EN_PROCESO);
        }

        @Test
        @DisplayName("finalizar (válida): pasa a COMPLETO y registra fechaFinalizacion y tiempoRestanteSegundos = 0")
        void finalizar_pasaACompleto() {
            Cuestionario c = crearCuestionario(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.EN_PROCESO);

            c.finalizar(AHORA);

            assertThat(c.getEstado()).isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.COMPLETO);
            assertThat(c.obtenerEstado()).isInstanceOf(Completo.class);
            assertThat(c.getFechaFinalizacion()).isEqualTo(AHORA);
            assertThat(c.getFechaCambioEstado()).isEqualTo(AHORA);
            assertThat(c.getTiempoRestanteSegundos()).isZero();
        }

        @Test
        @DisplayName("vencer (válida): pasa a INCOMPLETO y actualiza fechaCambioEstado y tiempoRestanteSegundos = 0")
        void vencer_pasaAIncompleto() {
            Cuestionario c = crearCuestionario(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.EN_PROCESO);

            c.vencer(AHORA);

            assertThat(c.getEstado()).isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.INCOMPLETO);
            assertThat(c.obtenerEstado()).isInstanceOf(Incompleto.class);
            assertThat(c.getFechaCambioEstado()).isEqualTo(AHORA);
            assertThat(c.getTiempoRestanteSegundos()).isZero();
        }
    }

    @Nested
    @DisplayName("Estado final Completo")
    class CompletoTests {

        @Test
        @DisplayName("Todas las transiciones (iniciar, responderBloque, finalizar, vencer) lanzan ReglaNegocioException (422)")
        void todasLasTransicionesLanzan422() {
            Cuestionario c = crearCuestionario(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.COMPLETO);

            assertThatThrownBy(() -> c.iniciar(AHORA)).isInstanceOf(ReglaNegocioException.class);
            assertThatThrownBy(() -> c.responderBloque(AHORA)).isInstanceOf(ReglaNegocioException.class);
            assertThatThrownBy(() -> c.finalizar(AHORA)).isInstanceOf(ReglaNegocioException.class);
            assertThatThrownBy(() -> c.vencer(AHORA)).isInstanceOf(ReglaNegocioException.class);

            assertThat(c.getEstado()).isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.COMPLETO);
        }
    }

    @Nested
    @DisplayName("Estado final Incompleto")
    class IncompletoTests {

        @Test
        @DisplayName("Todas las transiciones (iniciar, responderBloque, finalizar, vencer) lanzan ReglaNegocioException (422)")
        void todasLasTransicionesLanzan422() {
            Cuestionario c = crearCuestionario(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.INCOMPLETO);

            assertThatThrownBy(() -> c.iniciar(AHORA)).isInstanceOf(ReglaNegocioException.class);
            assertThatThrownBy(() -> c.responderBloque(AHORA)).isInstanceOf(ReglaNegocioException.class);
            assertThatThrownBy(() -> c.finalizar(AHORA)).isInstanceOf(ReglaNegocioException.class);
            assertThatThrownBy(() -> c.vencer(AHORA)).isInstanceOf(ReglaNegocioException.class);

            assertThat(c.getEstado()).isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.INCOMPLETO);
        }
    }

    @Nested
    @DisplayName("Estado final SinContestar")
    class SinContestarTests {

        @Test
        @DisplayName("Todas las transiciones (iniciar, responderBloque, finalizar, vencer) lanzan ReglaNegocioException (422)")
        void todasLasTransicionesLanzan422() {
            Cuestionario c = crearCuestionario(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.SIN_CONTESTAR);

            assertThatThrownBy(() -> c.iniciar(AHORA)).isInstanceOf(ReglaNegocioException.class);
            assertThatThrownBy(() -> c.responderBloque(AHORA)).isInstanceOf(ReglaNegocioException.class);
            assertThatThrownBy(() -> c.finalizar(AHORA)).isInstanceOf(ReglaNegocioException.class);
            assertThatThrownBy(() -> c.vencer(AHORA)).isInstanceOf(ReglaNegocioException.class);

            assertThat(c.getEstado()).isEqualTo(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.SIN_CONTESTAR);
        }
    }

    private Cuestionario crearCuestionario(
            ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario estado) {
        Cuestionario c = new Cuestionario();
        c.setId(1L);
        c.setEstado(estado);
        c.setTiempoMaximoMinutos(60);
        c.setCantidadAccesos(0);
        c.setFechaCreacion(AHORA.minusHours(1));
        return c;
    }
}
