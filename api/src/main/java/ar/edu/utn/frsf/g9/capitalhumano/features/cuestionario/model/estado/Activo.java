package ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.estado;

import ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.Cuestionario;
import ar.edu.utn.frsf.g9.capitalhumano.shared.exception.ReglaNegocioException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.function.Consumer;

/**
 * Estado concreto {@code ACTIVO} del patrón State para {@link Cuestionario}.
 *
 * <p>Transiciones válidas:
 * <ul>
 *     <li>{@link #iniciar(Cuestionario, LocalDateTime, Runnable)} -> {@link EnProceso}</li>
 *     <li>{@link #vencer(Cuestionario, LocalDateTime)} -> {@link SinContestar} (Flujo 1.B)</li>
 * </ul>
 * Las operaciones {@code responderBloque} y {@code finalizar} lanzan {@link ReglaNegocioException} (422).</p>
 */
public class Activo implements EstadoCuestionario {

    public static final Activo INSTANCIA = new Activo();

    public Activo() {
    }

    @Override
    public void iniciar(Cuestionario cuestionario, LocalDateTime ahora, Runnable preparadorPrimerInicio) {
        if (preparadorPrimerInicio != null) {
            preparadorPrimerInicio.run();
        }
        int accesosActuales = cuestionario.getCantidadAccesos() != null ? cuestionario.getCantidadAccesos() : 0;
        cuestionario.setCantidadAccesos(accesosActuales + 1);
        cuestionario.setFechaInicio(ahora);
        cuestionario.setFechaUltimoIngreso(ahora);
        Integer tiempoMaxMinutos = cuestionario.obtenerTiempoMaximoMinutosEfectivo();
        if (tiempoMaxMinutos != null) {
            cuestionario.setTiempoRestanteSegundos(tiempoMaxMinutos * 60);
        }
        cuestionario.cambiarEstado(EnProceso.INSTANCIA, ahora);
    }

    @Override
    public void responderBloque(Cuestionario cuestionario, LocalDateTime ahora, Runnable accionResponder) {
        throw new ReglaNegocioException(
                "El cuestionario debe encontrarse en estado EN_PROCESO para responder bloques (estado actual: ACTIVO)."
        );
    }

    @Override
    public void finalizar(Cuestionario cuestionario, LocalDateTime ahora) {
        throw new ReglaNegocioException(
                "No se puede finalizar un cuestionario que aún no fue iniciado (estado actual: ACTIVO)."
        );
    }

    @Override
    public void vencer(Cuestionario cuestionario, LocalDateTime ahora) {
        cuestionario.cambiarEstado(SinContestar.INSTANCIA, ahora);
    }

    @Override
    public void validarDisponibilidad(Cuestionario cuestionario,
                                      LocalDateTime ahora,
                                      int maxHorasEnEstadoActivo,
                                      boolean verificarLimiteAccesos,
                                      int maxAccesos,
                                      Consumer<Cuestionario> alPersistirVencimiento) {
        if (cuestionario.getFechaCreacion() != null) {
            Duration tiempoEnActivo = Duration.between(cuestionario.getFechaCreacion(), ahora);
            Duration limiteActivo = Duration.ofHours(maxHorasEnEstadoActivo);
            if (tiempoEnActivo.compareTo(limiteActivo) > 0) {
                vencer(cuestionario, ahora);
                if (alPersistirVencimiento != null) {
                    alPersistirVencimiento.accept(cuestionario);
                }
                throw new ReglaNegocioException(
                        "Se superó el tiempo máximo permitido en estado activo ("
                                + maxHorasEnEstadoActivo
                                + " horas). El cuestionario pasó a estado Sin Contestar."
                );
            }
        }

        if (verificarLimiteAccesos) {
            int accesosActuales = cuestionario.getCantidadAccesos() != null ? cuestionario.getCantidadAccesos() : 0;
            if (accesosActuales >= maxAccesos) {
                cuestionario.cambiarEstado(Incompleto.INSTANCIA, ahora);
                if (alPersistirVencimiento != null) {
                    alPersistirVencimiento.accept(cuestionario);
                }
                throw new ReglaNegocioException(
                        "Se alcanzó la cantidad máxima de accesos permitidos ("
                                + maxAccesos
                                + "). El cuestionario pasó a estado Incompleto."
                );
            }
        }
    }

    @Override
    public ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario aEnum() {
        return ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.ACTIVO;
    }
}
