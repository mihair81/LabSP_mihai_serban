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

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de non-regresie pentru API-ul RoboLog (add / view / summary).
 * Ruleaza pe o baza H2 in memorie (profilul "test").
 * Trebuie sa treaca la fel si INAINTE, si DUPA mutarea bazei de date.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RobotApiNonRegressionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RobotRepository robotRepository;

    @BeforeEach
    void cleanDatabase() {
        // fiecare test porneste de la o baza goala
        robotRepository.deleteAll();
    }

    // helpers

    /** Trimite un POST cu JSON, verifica 201 Created si intoarce id-ul creat. */
    private long create(String url, String json) throws Exception {
        String body = mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(body, "$.id");
        return id.longValue();
    }

    /**
     * Construieste robotul de test si intoarce id-ul lui:
     * PETER - Locomotie - Servo stanga  (35 lei, 55 g, nota)
     *                   - Servo dreapta (35 lei, 55 g)
     *       - Control   - Arduino Nano  (40 lei, 7 g, poza)
     */
    private long buildPeter() throws Exception {
        long robot = create("/api/robots", """
                {"name": "PETER", "description": "robot patruped"}""");

        long locomotie = create("/api/robots/" + robot + "/subsystems", """
                {"name": "Locomotie"}""");
        long servoStanga = create("/api/subsystems/" + locomotie + "/components", """
                {"name": "Servo stanga"}""");
        create("/api/components/" + servoStanga + "/elements", """
                {"type": "cost", "amountLei": 35}""");
        create("/api/components/" + servoStanga + "/elements", """
                {"type": "weight", "grams": 55}""");
        create("/api/components/" + servoStanga + "/elements", """
                {"type": "note", "text": "picior stang fata"}""");

        long servoDreapta = create("/api/subsystems/" + locomotie + "/components", """
                {"name": "Servo dreapta"}""");
        create("/api/components/" + servoDreapta + "/elements", """
                {"type": "cost", "amountLei": 35}""");
        create("/api/components/" + servoDreapta + "/elements", """
                {"type": "weight", "grams": 55}""");

        long control = create("/api/robots/" + robot + "/subsystems", """
                {"name": "Control"}""");
        long arduino = create("/api/subsystems/" + control + "/components", """
                {"name": "Arduino Nano"}""");
        create("/api/components/" + arduino + "/elements", """
                {"type": "cost", "amountLei": 40}""");
        create("/api/components/" + arduino + "/elements", """
                {"type": "weight", "grams": 7}""");
        create("/api/components/" + arduino + "/elements", """
                {"type": "photo", "url": "https://example.com/arduino.jpg"}""");

        return robot;
    }

    // add

    @Test
    @DisplayName("POST /api/robots creeaza un robot gol, cu id")
    void addRobot_returnsCreatedRobot() throws Exception {
        mockMvc.perform(post("/api/robots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "PETER", "description": "robot patruped"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("PETER"))
                .andExpect(jsonPath("$.description").value("robot patruped"))
                .andExpect(jsonPath("$.subsystems", hasSize(0)));
    }

    @Test
    @DisplayName("POST element pastreaza tipul si valoarea (note/photo/cost/weight)")
    void addElement_keepsTypeAndValue() throws Exception {
        long robot = create("/api/robots", """
                {"name": "R"}""");
        long sub = create("/api/robots/" + robot + "/subsystems", """
                {"name": "S"}""");
        long comp = create("/api/subsystems/" + sub + "/components", """
                {"name": "C"}""");

        mockMvc.perform(post("/api/components/" + comp + "/elements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "cost", "amountLei": 12.5}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("cost"))
                .andExpect(jsonPath("$.amountLei", closeTo(12.5, 0.001)));

        mockMvc.perform(post("/api/components/" + comp + "/elements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "photo", "url": "https://example.com/a.jpg"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("photo"))
                .andExpect(jsonPath("$.url").value("https://example.com/a.jpg"));
    }

    // view

    @Test
    @DisplayName("GET /api/robots/{id} intoarce arborele complet, in ordinea adaugarii")
    void viewRobot_returnsFullTree() throws Exception {
        long robot = buildPeter();

        mockMvc.perform(get("/api/robots/" + robot))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("PETER"))
                .andExpect(jsonPath("$.subsystems", hasSize(2)))
                .andExpect(jsonPath("$.subsystems[0].name").value("Locomotie"))
                .andExpect(jsonPath("$.subsystems[0].components", hasSize(2)))
                .andExpect(jsonPath("$.subsystems[0].components[0].name").value("Servo stanga"))
                .andExpect(jsonPath("$.subsystems[0].components[0].elements", hasSize(3)))
                .andExpect(jsonPath("$.subsystems[0].components[0].elements[0].type").value("cost"))
                .andExpect(jsonPath("$.subsystems[0].components[0].elements[0].amountLei", closeTo(35.0, 0.001)))
                .andExpect(jsonPath("$.subsystems[0].components[0].elements[1].type").value("weight"))
                .andExpect(jsonPath("$.subsystems[0].components[0].elements[1].grams").value(55))
                .andExpect(jsonPath("$.subsystems[0].components[0].elements[2].type").value("note"))
                .andExpect(jsonPath("$.subsystems[0].components[0].elements[2].text").value("picior stang fata"))
                .andExpect(jsonPath("$.subsystems[1].name").value("Control"))
                .andExpect(jsonPath("$.subsystems[1].components[0].name").value("Arduino Nano"))
                .andExpect(jsonPath("$.subsystems[1].components[0].elements[2].type").value("photo"));
    }

    @Test
    @DisplayName("GET /api/robots intoarce toti robotii")
    void viewAllRobots_listsEveryRobot() throws Exception {
        create("/api/robots", """
                {"name": "PETER"}""");
        create("/api/robots", """
                {"name": "WALL-E"}""");

        mockMvc.perform(get("/api/robots"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("PETER"))
                .andExpect(jsonPath("$[1].name").value("WALL-E"));
    }

    @Test
    @DisplayName("GET pe subsistem si pe componenta intoarce doar acea parte din arbore")
    void viewSubsystemAndComponent() throws Exception {
        long robot = create("/api/robots", """
                {"name": "R"}""");
        long sub = create("/api/robots/" + robot + "/subsystems", """
                {"name": "Alimentare"}""");
        long comp = create("/api/subsystems/" + sub + "/components", """
                {"name": "Baterie LiPo"}""");
        create("/api/components/" + comp + "/elements", """
                {"type": "weight", "grams": 180}""");

        mockMvc.perform(get("/api/subsystems/" + sub))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alimentare"))
                .andExpect(jsonPath("$.components[0].name").value("Baterie LiPo"));

        mockMvc.perform(get("/api/components/" + comp))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Baterie LiPo"))
                .andExpect(jsonPath("$.elements[0].grams").value(180));
    }

    // summary

    @Test
    @DisplayName("GET /api/robots/{id}/summary calculeaza totalurile corect")
    void summary_returnsCorrectTotals() throws Exception {
        long robot = buildPeter();

        mockMvc.perform(get("/api/robots/" + robot + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.robotName").value("PETER"))
                .andExpect(jsonPath("$.totalCostLei", closeTo(110.0, 0.001)))
                .andExpect(jsonPath("$.totalWeightGrams").value(117))
                .andExpect(jsonPath("$.subsystems").value(2))
                .andExpect(jsonPath("$.components").value(3))
                .andExpect(jsonPath("$.notes").value(1))
                .andExpect(jsonPath("$.photos").value(1))
                .andExpect(jsonPath("$.bySubsystem", hasSize(2)))
                .andExpect(jsonPath("$.bySubsystem[0].name").value("Locomotie"))
                .andExpect(jsonPath("$.bySubsystem[0].costLei", closeTo(70.0, 0.001)))
                .andExpect(jsonPath("$.bySubsystem[0].weightGrams").value(110))
                .andExpect(jsonPath("$.bySubsystem[0].components").value(2))
                .andExpect(jsonPath("$.bySubsystem[1].name").value("Control"))
                .andExpect(jsonPath("$.bySubsystem[1].costLei", closeTo(40.0, 0.001)))
                .andExpect(jsonPath("$.bySubsystem[1].weightGrams").value(7));
    }

    @Test
    @DisplayName("Summary pentru un robot fara subsisteme are totaluri zero")
    void summary_emptyRobot_isZero() throws Exception {
        long robot = create("/api/robots", """
                {"name": "Gol"}""");

        mockMvc.perform(get("/api/robots/" + robot + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCostLei", closeTo(0.0, 0.001)))
                .andExpect(jsonPath("$.totalWeightGrams").value(0))
                .andExpect(jsonPath("$.bySubsystem", hasSize(0)));
    }

    // erori

    @Test
    @DisplayName("Id-uri inexistente intorc 404 Not Found")
    void unknownIds_return404() throws Exception {
        mockMvc.perform(get("/api/robots/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/robots/999999/summary"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/robots/999999/subsystems")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "X"}"""))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/components/999999/elements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type": "note", "text": "x"}"""))
                .andExpect(status().isNotFound());
    }
}