package ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario;

import ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.dao.CuestionarioDAO;
import ar.edu.utn.frsf.g9.capitalhumano.features.cuestionario.dao.ResultadoDAO;
import ar.edu.utn.frsf.g9.capitalhumano.features.evaluacion.dao.EvaluacionDAO;
import ar.edu.utn.frsf.g9.capitalhumano.features.factor.dao.FactorDAO;
import ar.edu.utn.frsf.g9.capitalhumano.features.factor.model.Factor;
import ar.edu.utn.frsf.g9.capitalhumano.features.pregunta.model.OpcionRespuesta;
import ar.edu.utn.frsf.g9.capitalhumano.features.pregunta.model.Pregunta;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.WebApplicationContext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test de integración HTTP E2E que valida el flujo completo con JWT real:
 * CU 025 (asignar cuestionario a un candidato con ID != 1) -> CU 001 (login candidato -> JWT)
 * -> CU 026 (instrucciones, iniciar, responder todos los bloques y aislamiento entre candidatos).
 */
@SpringBootTest
class CuestionarioJwtFlowIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    @Qualifier("springSecurityFilterChain")
    private Filter springSecurityFilterChain;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .addFilters(springSecurityFilterChain)
                .build();
    }

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EvaluacionDAO evaluacionDAO;

    @Autowired
    private CuestionarioDAO cuestionarioDAO;

    @Autowired
    private ResultadoDAO resultadoDAO;

    @Autowired
    private FactorDAO factorDAO;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    @DisplayName("Candidato distinto de ID 1 puede autenticarse con JWT y completar su cuestionario asignado")
    void candidatoDistintoDeUno_autenticaConJwtYCompletaCuestionario() throws Exception {
        Long evaluacionId = null;
        Long cuestionarioId = null;

        try {
            // 1. CU 025: Asignar cuestionario al candidato ID 4 (ANA FERNÁNDEZ, DNI 30456789) para puesto ID 1
            MvcResult evalResult = mockMvc.perform(post("/api/evaluaciones")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "puestoId": 1,
                                      "candidatoIds": [4]
                                    }
                                    """))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.cuestionarios[0].candidatoId").value(4))
                    .andReturn();

            JsonNode evalJson = objectMapper.readTree(evalResult.getResponse().getContentAsString());
            evaluacionId = evalJson.get("evaluacionId").asLong();
            JsonNode cuestionarioNode = evalJson.get("cuestionarios").get(0);
            cuestionarioId = cuestionarioNode.get("cuestionarioId").asLong();
            String claveAcceso = cuestionarioNode.get("claveAcceso").asText();

            // 2. CU 001: Login del candidato ID 4 -> obtiene JWT real
            MvcResult loginResult = mockMvc.perform(post("/api/auth/candidato")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "tipoDocumento", "DNI",
                                    "numeroDocumento", "30456789",
                                    "clave", claveAcceso
                            ))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.rol").value("CANDIDATO"))
                    .andExpect(jsonPath("$.usuarioId").value(4))
                    .andExpect(jsonPath("$.cuestionarioId").value(cuestionarioId))
                    .andReturn();

            String token = objectMapper.readTree(loginResult.getResponse().getContentAsString())
                    .get("token").asText();
            assertThat(token).isNotBlank();

            // 3. Aislamiento: candidato 4 NO puede acceder al cuestionario ID 6 (de candidato 1)
            mockMvc.perform(get("/api/cuestionarios/6/instrucciones")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isNotFound());

            // 4. CU 026 Paso 1: Obtener instrucciones del cuestionario asignado al candidato 4
            mockMvc.perform(get("/api/cuestionarios/{id}/instrucciones", cuestionarioId)
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(cuestionarioId))
                    .andExpect(jsonPath("$.estado").value("ACTIVO"))
                    .andExpect(jsonPath("$.nombrePuesto").value("DESARROLLADOR SENIOR"));

            // 5. CU 026 Paso 2: Iniciar el cuestionario
            MvcResult initResult = mockMvc.perform(post("/api/cuestionarios/{id}/iniciar", cuestionarioId)
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.estado").value("EN_PROCESO"))
                    .andExpect(jsonPath("$.bloqueActual.numero").value(1))
                    .andReturn();

            JsonNode bloqueActual = objectMapper.readTree(initResult.getResponse().getContentAsString())
                    .get("bloqueActual");

            // 6. CU 026 Pasos 5-8: Responder todos los bloques hasta completar
            boolean completado = false;
            int safetyCounter = 0;
            while (!completado && safetyCounter++ < 10) {
                int numeroBloque = bloqueActual.get("numero").asInt();
                List<Map<String, Object>> respuestas = new ArrayList<>();
                for (JsonNode pregunta : bloqueActual.get("preguntas")) {
                    assertThat(pregunta.get("opciones").size()).isGreaterThanOrEqualTo(2);
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("preguntaAsignadaId", pregunta.get("preguntaAsignadaId").asLong());
                    item.put("opcionId", pregunta.get("opciones").get(0).get("id").asLong());
                    respuestas.add(item);
                }

                MvcResult respResult = mockMvc.perform(
                                post("/api/cuestionarios/{id}/bloques/{numero}/respuestas", cuestionarioId, numeroBloque)
                                        .header("Authorization", "Bearer " + token)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(Map.of("respuestas", respuestas))))
                        .andExpect(status().isOk())
                        .andReturn();

                JsonNode respJson = objectMapper.readTree(respResult.getResponse().getContentAsString());
                completado = respJson.get("completado").asBoolean();
                if (!completado) {
                    bloqueActual = respJson.get("bloqueSiguiente");
                }
            }

            assertThat(completado).isTrue();
            assertThat(cuestionarioDAO.findById(cuestionarioId).orElseThrow().getEstado().name())
                    .isEqualTo("COMPLETO");
        } finally {
            Long finalCuestionarioId = cuestionarioId;
            Long finalEvaluacionId = evaluacionId;
            transactionTemplate.executeWithoutResult(status -> {
                if (finalCuestionarioId != null) {
                    resultadoDAO.findByCuestionarioId(finalCuestionarioId).ifPresent(r -> {
                        resultadoDAO.delete(r);
                        resultadoDAO.flush();
                    });
                }
                if (finalEvaluacionId != null) {
                    evaluacionDAO.findById(finalEvaluacionId).ifPresent(e -> {
                        evaluacionDAO.delete(e);
                        evaluacionDAO.flush();
                    });
                }
            });
        }
    }

    @Test
    @DisplayName("Seed y flujo CU 25 -> CU 26: factores con 6, 2 y 1 preguntas (ponderaciones suman 10) y reingreso idéntico en H2")
    void seedYCuestionariosPorCandidato_seleccionEnCU26YReingresoIdentico() throws Exception {
        // 1. Verificar estructura del seed en H2
        transactionTemplate.executeWithoutResult(status -> {
            List<Factor> factores = factorDAO.findActivosConPreguntasByCompetenciaIdIn(List.of(1L, 2L, 3L, 4L, 5L));
            Map<String, Integer> conteoPorCodigo = new LinkedHashMap<>();
            for (Factor f : factores) {
                List<Pregunta> activas = f.getPreguntasActivas();
                conteoPorCodigo.put(f.getCodigo(), activas.size());
                for (Pregunta p : activas) {
                    assertThat(p.getOpciones()).hasSizeGreaterThanOrEqualTo(2);
                    double suma = p.getOpciones().stream()
                            .mapToDouble(OpcionRespuesta::getPonderacion)
                            .sum();
                    assertThat(suma).isEqualTo(10.0);
                }
            }
            assertThat(conteoPorCodigo.get("FAC-01")).isGreaterThanOrEqualTo(6);
            assertThat(conteoPorCodigo.get("FAC-02")).isGreaterThanOrEqualTo(6);
            assertThat(conteoPorCodigo.get("FAC-03")).isGreaterThanOrEqualTo(6);
            assertThat(conteoPorCodigo.get("FAC-04")).isGreaterThanOrEqualTo(6);
            assertThat(conteoPorCodigo.get("FAC-06")).isGreaterThanOrEqualTo(6);
            assertThat(conteoPorCodigo.get("FAC-07")).isEqualTo(2);
            assertThat(conteoPorCodigo.get("FAC-05")).isEqualTo(1);
            assertThat(conteoPorCodigo.get("FAC-08")).isEqualTo(1);
        });

        // 2. CU 25: generar evaluación para 2 candidatos (4 y 5) en puesto 1 sin elegir preguntas aún
        Long evaluacionId = null;
        try {
            MvcResult evalResult = mockMvc.perform(post("/api/evaluaciones")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "puestoId": 1,
                                      "candidatoIds": [4, 5]
                                    }
                                    """))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.cuestionarios[0].cantidadBloques").value(0))
                    .andExpect(jsonPath("$.cuestionarios[0].cantidadPreguntas").value(0))
                    .andExpect(jsonPath("$.cuestionarios[1].cantidadBloques").value(0))
                    .andExpect(jsonPath("$.cuestionarios[1].cantidadPreguntas").value(0))
                    .andReturn();

            JsonNode evalJson = objectMapper.readTree(evalResult.getResponse().getContentAsString());
            evaluacionId = evalJson.get("evaluacionId").asLong();

            JsonNode q4Node = evalJson.get("cuestionarios").get(0);
            Long q4Id = q4Node.get("cuestionarioId").asLong();
            String clave4 = q4Node.get("claveAcceso").asText();

            JsonNode q5Node = evalJson.get("cuestionarios").get(1);
            Long q5Id = q5Node.get("cuestionarioId").asLong();
            String clave5 = q5Node.get("claveAcceso").asText();

            String token4 = autenticarCandidato("DNI", "30456789", clave4);
            String token5 = autenticarCandidato("DNI", "32987654", clave5);

            // 3. Candidato 4 inicia (CU 26 paso 3) y reingresa (1.C): debe obtener exactamente las mismas preguntas
            MvcResult init4Primera = mockMvc.perform(post("/api/cuestionarios/{id}/iniciar", q4Id)
                            .header("Authorization", "Bearer " + token4))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.estado").value("EN_PROCESO"))
                    .andReturn();

            MvcResult init4Reingreso = mockMvc.perform(post("/api/cuestionarios/{id}/iniciar", q4Id)
                            .header("Authorization", "Bearer " + token4))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.estado").value("EN_PROCESO"))
                    .andReturn();

            JsonNode bloquePrimera = objectMapper.readTree(init4Primera.getResponse().getContentAsString()).get("bloqueActual");
            JsonNode bloqueReingreso = objectMapper.readTree(init4Reingreso.getResponse().getContentAsString()).get("bloqueActual");
            assertThat(bloqueReingreso).isEqualTo(bloquePrimera);

            // 4. Candidato 5 inicia su propio cuestionario independientemente
            mockMvc.perform(post("/api/cuestionarios/{id}/iniciar", q5Id)
                            .header("Authorization", "Bearer " + token5))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.estado").value("EN_PROCESO"))
                    .andExpect(jsonPath("$.totalBloques").value(2));
        } finally {
            Long finalEvaluacionId = evaluacionId;
            transactionTemplate.executeWithoutResult(status -> {
                if (finalEvaluacionId != null) {
                    evaluacionDAO.findById(finalEvaluacionId).ifPresent(e -> {
                        evaluacionDAO.delete(e);
                        evaluacionDAO.flush();
                    });
                }
            });
        }
    }

    private String autenticarCandidato(String tipoDoc, String nroDoc, String clave) throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/api/auth/candidato")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "tipoDocumento", tipoDoc,
                                "numeroDocumento", nroDoc,
                                "clave", clave
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(loginResult.getResponse().getContentAsString()).get("token").asText();
    }
}
