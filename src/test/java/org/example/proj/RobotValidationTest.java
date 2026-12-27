package org.example.proj;

import com.jayway.jsonpath.JsonPath;
import org.example.proj.repository.RobotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de validare: datele gresite trebuie respinse cu 400 Bad Request,
 * cu mesaj pe campul gresit, si nu trebuie sa ajunga in baza de date.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RobotValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RobotRepository robotRepository;

    private long componentId;

    @BeforeEach
    void setUp() throws Exception {
        robotRepository.deleteAll();
        // un robot -> subsistem -> componenta valide, pe care testam elementele
        long robot = create("/api/robots", """
                {"name": "PETER"}""");
        long sub = create("/api/robots/" + robot + "/subsystems", """
                {"name": "Locomotie"}""");
        componentId = create("/api/subsystems/" + sub + "/components", """
                {"name": "Servo"}""");
    }

    // ================= helpers =================

    private long create(String url, String json) throws Exception {
        String body = postJson(url, json)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(body, "$.id");
        return id.longValue();
    }

    private ResultActions postJson(String url, String json) throws Exception {
        return mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private ResultActions postElement(String json) throws Exception {
        return postJson("/api/components/" + componentId + "/elements", json);
    }

    // ================= nume obligatorii =================

    @Test
    @DisplayName("Robot fara nume -> 400, eroare pe campul name")
    void robotWithoutName_isRejected() throws Exception {
        postJson("/api/robots", """
                {"description": "fara nume"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    @DisplayName("Robot cu nume gol (doar spatii) -> 400")
    void robotWithBlankName_isRejected() throws Exception {
        postJson("/api/robots", """
                {"name": "   "}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    @DisplayName("Robotul invalid nu este salvat in baza de date")
    void invalidRobot_isNotSaved() throws Exception {
        postJson("/api/robots", """
                {"name": ""}""")
                .andExpect(status().isBadRequest());

        // in baza exista doar robotul valid din setUp
        mockMvc.perform(get("/api/robots"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("PETER"));
    }

    @Test
    @DisplayName("Subsistem fara nume -> 400")
    void subsystemWithoutName_isRejected() throws Exception {
        long robot = create("/api/robots", """
                {"name": "R"}""");

        postJson("/api/robots/" + robot + "/subsystems", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    @DisplayName("Componenta fara nume -> 400")
    void componentWithoutName_isRejected() throws Exception {
        long robot = create("/api/robots", """
                {"name": "R"}""");
        long sub = create("/api/robots/" + robot + "/subsystems", """
                {"name": "S"}""");

        postJson("/api/subsystems/" + sub + "/components", """
                {"name": ""}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    // ================= elemente =================

    @Test
    @DisplayName("Cost negativ -> 400, eroare pe amountLei")
    void negativeCost_isRejected() throws Exception {
        postElement("""
                {"type": "cost", "amountLei": -10}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amountLei").exists());
    }

    @Test
    @DisplayName("Cost fara valoare -> 400")
    void costWithoutValue_isRejected() throws Exception {
        postElement("""
                {"type": "cost"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amountLei").exists());
    }

    @Test
    @DisplayName("Cost care nu e numar -> 400")
    void costNotANumber_isRejected() throws Exception {
        postElement("""
                {"type": "cost", "amountLei": "abc"}""")
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Greutate negativa -> 400, eroare pe grams")
    void negativeWeight_isRejected() throws Exception {
        postElement("""
                {"type": "weight", "grams": -5}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.grams").exists());
    }

    @Test
    @DisplayName("Nota goala -> 400, eroare pe text")
    void emptyNote_isRejected() throws Exception {
        postElement("""
                {"type": "note", "text": ""}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.text").exists());
    }

    @Test
    @DisplayName("Poza cu link invalid -> 400, eroare pe url")
    void photoWithInvalidUrl_isRejected() throws Exception {
        postElement("""
                {"type": "photo", "url": "nu-e-link"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.url").exists());
    }

    @Test
    @DisplayName("Tip de element necunoscut -> 400")
    void unknownElementType_isRejected() throws Exception {
        postElement("""
                {"type": "culoare", "value": "rosu"}""")
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("JSON stricat -> 400")
    void malformedJson_isRejected() throws Exception {
        postJson("/api/robots", "{\"name\": ")
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Elementele invalide nu sunt salvate")
    void invalidElements_areNotSaved() throws Exception {
        postElement("""
                {"type": "cost", "amountLei": -1}""")
                .andExpect(status().isBadRequest());
        postElement("""
                {"type": "weight", "grams": -1}""")
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/components/" + componentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.elements", hasSize(0)));
    }

    // ================= limite valide =================

    @Test
    @DisplayName("Cost 0 si greutate 0 sunt acceptate (limita valida)")
    void zeroValues_areAccepted() throws Exception {
        postElement("""
                {"type": "cost", "amountLei": 0}""")
                .andExpect(status().isCreated());
        postElement("""
                {"type": "weight", "grams": 0}""")
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Poza cu link https valid este acceptata")
    void photoWithValidUrl_isAccepted() throws Exception {
        postElement("""
                {"type": "photo", "url": "https://example.com/servo.jpg"}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.url").value("https://example.com/servo.jpg"));
    }
}
