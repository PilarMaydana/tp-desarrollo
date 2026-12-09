package ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.estado;

import ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.Cuestionario;
import ar.edu.utn.frsf.g9.capitalhumano.shared.exception.ReglaNegocioException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.function.Consumer;

/**
 * Estado concreto {@code EN_PROCESO} del patrón State para {@link Cuestionario}.
 *
 * <p>Transiciones válidas:
 * <ul>
 *     <li>{@link #iniciar(Cuestionario, LocalDateTime, Runnable)} -> reingreso en {@link EnProceso} (Flujo 1.C, sin regenerar bloques ni modificar {@code fechaInicio})</li>
 *     <li>{@link #responderBloque(Cuestionario, LocalDateTime, Runnable)} -> permanece en {@link EnProceso}</li>
 *     <li>{@link #finalizar(Cuestionario, LocalDateTime)} -> {@link Completo}</li>
 *     <li>{@link #vencer(Cuestionario, LocalDateTime)} -> {@link Incompleto} (Flujo 1.A)</li>
 * </ul></p>
 */
public class EnProceso implements EstadoCuestionario {

    public static final EnProceso INSTANCIA = new EnProceso();

    public EnProceso() {
    }

    @Override
    public void iniciar(Cuestionario cuestionario, LocalDateTime ahora, Runnable preparadorPrimerInicio) {
        // Reingreso (Flujo 1.C): NO ejecuta preparadorPrimerInicio, NO regenera bloques ni altera fechaInicio
        int accesosActuales = cuestionario.getCantidadAccesos() != null ? cuestionario.getCantidadAccesos() : 0;
        cuestionario.setCantidadAccesos(accesosActuales + 1);
        cuestionario.setFechaUltimoIngreso(ahora);
        Integer tiempoMaxMinutos = cuestionario.obtenerTiempoMaximoMinutosEfectivo();
        if (tiempoMaxMinutos != null) {
            cuestionario.setTiempoRestanteSegundos((int) cuestionario.calcularSegundosRestantes(ahora));
        }
    }

    @Override
    public void responderBloque(Cuestionario cuestionario, LocalDateTime ahora, Runnable accionResponder) {
        if (accionResponder != null) {
            accionResponder.run();
        }
    }

    @Override
    public void finalizar(Cuestionario cuestionario, LocalDateTime ahora) {
        cuestionario.setFechaFinalizacion(ahora);
        cuestionario.setTiempoRestanteSegundos(0);
        cuestionario.cambiarEstado(Completo.INSTANCIA, ahora);
    }

    @Override
    public void vencer(Cuestionario cuestionario, LocalDateTime ahora) {
        cuestionario.setTiempoRestanteSegundos(0);
        cuestionario.cambiarEstado(Incompleto.INSTANCIA, ahora);
    }

    @Override
    public void validarDisponibilidad(Cuestionario cuestionario,
                                      LocalDateTime ahora,
                                      int maxHorasEnEstadoActivo,
                                      boolean verificarLimiteAccesos,
                                      int maxAccesos,
                                      Consumer<Cuestionario> alPersistirVencimiento) {
        if (cuestionario.getFechaInicio() != null) {
            Integer tiempoMaximoMinutos = cuestionario.obtenerTiempoMaximoMinutosEfectivo();
            if (tiempoMaximoMinutos == null) {
                throw new ReglaNegocioException("El cuestionario no posee un tiempo máximo configurado.");
            }
            Duration tiempoTranscurrido = Duration.between(cuestionario.getFechaInicio(), ahora);
            Duration limiteLlenado = Duration.ofMinutes(tiempoMaximoMinutos);
            if (tiempoTranscurrido.compareTo(limiteLlenado) > 0) {
                vencer(cuestionario, ahora);
                if (alPersistirVencimiento != null) {
                    alPersistirVencimiento.accept(cuestionario);
                }
                throw new ReglaNegocioException(
                        "Se superó el tiempo máximo permitido para completar el cuestionario ("
                                + tiempoMaximoMinutos
                                + " minutos). El cuestionario pasó a estado Incompleto."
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
        return ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.EN_PROCESO;
    }
}
