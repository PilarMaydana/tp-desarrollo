package ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.estado;

import ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.Cuestionario;
import ar.edu.utn.frsf.g9.capitalhumano.shared.exception.ReglaNegocioException;

import java.time.LocalDateTime;
import java.util.function.Consumer;

/**
 * Estado final {@code COMPLETO} del patrón State para {@link Cuestionario}.
 * No admite ninguna transición posterior; todas las operaciones lanzan {@link ReglaNegocioException} (422).
 */
public class Completo implements EstadoCuestionario {

    public static final Completo INSTANCIA = new Completo();

    public Completo() {
    }

    @Override
    public void iniciar(Cuestionario cuestionario, LocalDateTime ahora, Runnable preparadorPrimerInicio) {
        throw new ReglaNegocioException(
                "El cuestionario ya fue completado y no se encuentra disponible."
        );
    }

    @Override
    public void responderBloque(Cuestionario cuestionario, LocalDateTime ahora, Runnable accionResponder) {
        throw new ReglaNegocioException(
                "El cuestionario ya fue completado y no permite responder bloques."
        );
    }

    @Override
    public void finalizar(Cuestionario cuestionario, LocalDateTime ahora) {
        throw new ReglaNegocioException(
                "El cuestionario ya se encuentra finalizado en estado COMPLETO."
        );
    }

    @Override
    public void vencer(Cuestionario cuestionario, LocalDateTime ahora) {
        throw new ReglaNegocioException(
                "No se puede vencer un cuestionario que ya fue completado."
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
                "El cuestionario ya fue completado y no se encuentra disponible."
        );
    }

    @Override
    public ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario aEnum() {
        return ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario.COMPLETO;
    }
}
