package ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.estado;

import ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.Cuestionario;
import ar.edu.utn.frsf.g9.capitalhumano.shared.exception.ReglaNegocioException;

import java.time.LocalDateTime;
import java.util.function.Consumer;

/**
 * Estado final {@code INCOMPLETO} del patrón State para {@link Cuestionario}.
 * No admite ninguna transición posterior; todas las operaciones lanzan {@link ReglaNegocioException} (422).
 */
public class Incompleto implements EstadoCuestionario {

    public static final Incompleto INSTANCIA = new Incompleto();

    public Incompleto() {
    }

    @Override
    public void iniciar(Cuestionario cuestionario, LocalDateTime ahora, Runnable preparadorPrimerInicio) {
        throw new ReglaNegocioException(
                "El cuestionario se encuentra en estado incompleto y ya no está disponible."
        );
    }

    @Override
    public void responderBloque(Cuestionario cuestionario, LocalDateTime ahora, Runnable accionResponder) {
        throw new ReglaNegocioException(
                "El cuestionario se encuentra en estado incompleto y no permite responder bloques."
        );
    }

    @Override
    public void finalizar(Cuestionario cuestionario, LocalDateTime ahora) {
        throw new ReglaNegocioException(
                "No se puede finalizar un cuestionario que se encuentra en estado INCOMPLETO."
        );
    }

    @Override
    public void vencer(Cuestionario cuestionario, LocalDateTime ahora) {
        throw new ReglaNegocioException(
                "El cuestionario ya se encuentra vencido en estado INCOMPLETO."
        );
    }

    @Override
    public void validarDisponibilidad(Cuestionario cuestionario,
                                      LocalDateTime ahora,
                                      int maxHorasEnEstadoActivo,
                                      boolean verificarLimiteAccesos,
                                      int maxAccesos,
                                      Consumer<Cuestionario> alPersistirVencimiento) {
        throw new ReglaNegocioException(
                "El cuestionario se encuentra en estado incompleto y ya no está disponible."
        );
    }

    @Override
    public ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario aEnum() {
        return ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.INCOMPLETO;
    }
}
