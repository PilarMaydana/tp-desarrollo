package ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.estado;

import ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.Cuestionario;
import ar.edu.utn.frsf.g9.capitalhumano.shared.exception.ReglaNegocioException;

import java.time.LocalDateTime;
import java.util.function.Consumer;

/**
 * Interfaz del patrón de diseño <strong>State</strong> que modela el ciclo de vida
 * y las transiciones válidas de un {@link Cuestionario}.
 *
 * <p>Cada estado concreto ({@link Activo}, {@link EnProceso}, {@link Completo},
 * {@link Incompleto} y {@link SinContestar}) encapsula las reglas de transición y
 * disponibilidad propias de ese estado (CU 026), permitiendo únicamente las
 * transiciones válidas y lanzando {@link ReglaNegocioException} (HTTP 422) ante
 * cualquier operación no permitida.</p>
 *
 * <p>La persistencia continúa utilizando el enum
 * {@link ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario};
 * el mapeo bidireccional se realiza mediante {@link #aEnum()} y
 * {@link #desde(ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario)}.</p>
 */
public interface EstadoCuestionario {

    /**
     * Inicia un cuestionario en estado {@link Activo} (pasando a {@link EnProceso}) o registra
     * un reingreso válido cuando ya se encuentra {@link EnProceso} (Flujo 1.C del CU 026).
     *
     * @param cuestionario           contexto del patrón State
     * @param ahora                  fecha/hora actual
     * @param preparadorPrimerInicio acción opcional a ejecutar únicamente en el primer inicio desde {@link Activo}
     * @throws ReglaNegocioException si el estado actual no permite iniciar ni reingresar
     */
    void iniciar(Cuestionario cuestionario, LocalDateTime ahora, Runnable preparadorPrimerInicio);

    /**
     * Sobrecarga de conveniencia de {@link #iniciar(Cuestionario, LocalDateTime, Runnable)}
     * sin acción de preparación adicional.
     *
     * @param cuestionario contexto del patrón State
     * @param ahora        fecha/hora actual
     * @throws ReglaNegocioException si el estado actual no permite iniciar ni reingresar
     */
    default void iniciar(Cuestionario cuestionario, LocalDateTime ahora) {
        iniciar(cuestionario, ahora, null);
    }

    /**
     * Valida y ejecuta la operación de responder un bloque del cuestionario.
     * Solo es válida cuando el cuestionario está en estado {@link EnProceso}.
     *
     * @param cuestionario    contexto del patrón State
     * @param ahora           fecha/hora actual
     * @param accionResponder acción opcional a ejecutar si el estado permite responder bloques
     * @throws ReglaNegocioException si el estado actual no permite responder bloques
     */
    void responderBloque(Cuestionario cuestionario, LocalDateTime ahora, Runnable accionResponder);

    /**
     * Sobrecarga de conveniencia de {@link #responderBloque(Cuestionario, LocalDateTime, Runnable)}
     * sin acción adicional.
     *
     * @param cuestionario contexto del patrón State
     * @param ahora        fecha/hora actual
     * @throws ReglaNegocioException si el estado actual no permite responder bloques
     */
    default void responderBloque(Cuestionario cuestionario, LocalDateTime ahora) {
        responderBloque(cuestionario, ahora, null);
    }

    /**
     * Finaliza el cuestionario transitando de {@link EnProceso} a {@link Completo}.
     *
     * @param cuestionario contexto del patrón State
     * @param ahora        fecha/hora de finalización
     * @throws ReglaNegocioException si el estado actual no permite finalizar
     */
    void finalizar(Cuestionario cuestionario, LocalDateTime ahora);

    /**
     * Vence el cuestionario según su estado actual:
     * {@link Activo} pasa a {@link SinContestar} (Flujo 1.B) y
     * {@link EnProceso} pasa a {@link Incompleto} (Flujo 1.A).
     *
     * @param cuestionario contexto del patrón State
     * @param ahora        fecha/hora del vencimiento
     * @throws ReglaNegocioException si el estado actual es final y no puede vencer
     */
    void vencer(Cuestionario cuestionario, LocalDateTime ahora);

    /**
     * Valida la disponibilidad del cuestionario en el instante {@code ahora} aplicando
     * las reglas propias de cada estado (estados finales, vencimiento 1.B / 1.A y límite de accesos).
     * Si corresponde cambiar de estado por vencimiento o límite superado, ejecuta la transición,
     * notifica mediante {@code alPersistirVencimiento} y lanza {@link ReglaNegocioException}.
     *
     * @param cuestionario           contexto del patrón State
     * @param ahora                  fecha/hora actual
     * @param maxHorasEnEstadoActivo máximo de horas permitido en estado {@link Activo}
     * @param verificarLimiteAccesos {@code true} cuando se debe verificar el máximo de accesos (al iniciar)
     * @param maxAccesos             límite máximo de accesos permitidos
     * @param alPersistirVencimiento callback opcional para persistir el cambio de estado antes de lanzar 422
     * @throws ReglaNegocioException si el cuestionario no está disponible o venció
     */
    void validarDisponibilidad(Cuestionario cuestionario,
                               LocalDateTime ahora,
                               int maxHorasEnEstadoActivo,
                               boolean verificarLimiteAccesos,
                               int maxAccesos,
                               Consumer<Cuestionario> alPersistirVencimiento);

    /**
     * Retorna el valor del enum persistible equivalente a este estado.
     *
     * @return enum {@link ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario}
     */
    ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario aEnum();

    /**
     * Mapea el enum persistido a la implementación concreta correspondiente del patrón State.
     *
     * @param estadoEnum valor del enum almacenado en base de datos
     * @return instancia del estado concreto correspondiente
     * @throws IllegalArgumentException si {@code estadoEnum} es {@code null}
     */
    static EstadoCuestionario desde(
            ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.model.EstadoCuestionario estadoEnum) {
        if (estadoEnum == null) {
            throw new IllegalArgumentException("El estado del cuestionario no puede ser nulo.");
        }
        return switch (estadoEnum) {
            case ACTIVO -> Activo.INSTANCIA;
            case EN_PROCESO -> EnProceso.INSTANCIA;
            case COMPLETO -> Completo.INSTANCIA;
            case INCOMPLETO -> Incompleto.INSTANCIA;
            case SIN_CONTESTAR -> SinContestar.INSTANCIA;
        };
    }
}
