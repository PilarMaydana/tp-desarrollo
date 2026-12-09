package ar.edu.utn.frsf.g9.capitalhumano.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de binding y validación al arrancar para {@link CuestionarioProperties}.
 */
class CuestionarioPropertiesTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(TestConfig.class);

    @Test
    @DisplayName("Valor por defecto de preguntasPorFactor es 2")
    void defaultPreguntasPorFactorEsDos() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            CuestionarioProperties props = context.getBean(CuestionarioProperties.class);
            assertThat(props.getPreguntasPorFactor()).isEqualTo(2);
        });
    }

    @Test
    @DisplayName("Acepta preguntasPorFactor >= 2 (ej. 3) desde propiedades")
    void aceptaValorMayorOIgualADos() {
        contextRunner
                .withPropertyValues("capitalhumano.cuestionario.preguntas-por-factor=3")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    CuestionarioProperties props = context.getBean(CuestionarioProperties.class);
                    assertThat(props.getPreguntasPorFactor()).isEqualTo(3);
                });
    }

    @Test
    @DisplayName("Falla al arrancar si preguntasPorFactor es menor a 2 (ej. 1)")
    void fallaAlArrancarSiPreguntasPorFactorMenorADos() {
        contextRunner
                .withPropertyValues("capitalhumano.cuestionario.preguntas-por-factor=1")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("preguntasPorFactor");
                });
    }

    @Configuration
    @EnableConfigurationProperties(CuestionarioProperties.class)
    static class TestConfig {
    }
}
