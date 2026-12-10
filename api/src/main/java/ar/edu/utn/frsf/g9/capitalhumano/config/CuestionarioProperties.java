package ar.edu.utn.frsf.g9.capitalhumano.config;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

/**
 * Propiedades de configuración del módulo de cuestionarios (CU 026).
 * Se leen desde {@code application.yml} bajo el prefijo {@code capitalhumano.cuestionario}.
 */
@Component
@Validated
@ConfigurationProperties(prefix = "capitalhumano.cuestionario")
public class CuestionarioProperties {

    private String instrucciones = "Lea atentamente cada pregunta y seleccione la opción que mejor refleje su criterio.";
    private int maxAccesos = 3;
    private int maxHorasEnEstadoActivo = 72;

    @Min(value = 2, message = "La cantidad de preguntas por factor debe ser como mínimo 2")
    private int preguntasPorFactor = 2;

    public CuestionarioProperties() {
    }

    public CuestionarioProperties(String instrucciones, int maxAccesos, int maxHorasEnEstadoActivo) {
        this(instrucciones, maxAccesos, maxHorasEnEstadoActivo, 2);
    }

    public CuestionarioProperties(String instrucciones,
                                  int maxAccesos,
                                  int maxHorasEnEstadoActivo,
                                  int preguntasPorFactor) {
        this.instrucciones = instrucciones;
        this.maxAccesos = maxAccesos;
        this.maxHorasEnEstadoActivo = maxHorasEnEstadoActivo;
        this.preguntasPorFactor = preguntasPorFactor;
    }

    public String getInstrucciones() {
        return instrucciones;
    }

    public void setInstrucciones(String instrucciones) {
        this.instrucciones = instrucciones;
    }

    public int getMaxAccesos() {
        return maxAccesos;
    }

    public void setMaxAccesos(int maxAccesos) {
        this.maxAccesos = maxAccesos;
    }

    public int getMaxHorasEnEstadoActivo() {
        return maxHorasEnEstadoActivo;
    }

    public void setMaxHorasEnEstadoActivo(int maxHorasEnEstadoActivo) {
        this.maxHorasEnEstadoActivo = maxHorasEnEstadoActivo;
    }

    public int getPreguntasPorFactor() {
        return preguntasPorFactor;
    }

    public void setPreguntasPorFactor(int preguntasPorFactor) {
        this.preguntasPorFactor = preguntasPorFactor;
    }
}
