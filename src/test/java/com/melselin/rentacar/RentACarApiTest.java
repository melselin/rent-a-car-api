package com.melselin.rentacar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Talks to the whole application over HTTP, with a real PostgreSQL behind it. */
@Testcontainers
@AutoConfigureMockMvc
@SpringBootTest(properties = {
    "DB_PASSWORD=not-used-here",
    "JWT_SECRET=b25seS1mb3ItdGVzdHMtb25seS1mb3ItdGVzdHMtMTIzNDU2",
    "ADMIN_EMAIL=admin@example.com",
    "ADMIN_PASSWORD=admin-for-tests"
})
class RentACarApiTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> DATABASE = new PostgreSQLContainer<>("postgres:17-alpine");

    private static final AtomicInteger COUNTER = new AtomicInteger();
    private static final LocalDate TODAY = LocalDate.now();

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;
    @Autowired
    private JdbcTemplate sql;

    private String admin;
    private String anna;
    private int brand;
    private int color;
    private int car;

    @BeforeEach
    void setUp() throws Exception {
        admin = login("admin@example.com", "admin-for-tests");
        anna = register("anna" + next() + "@example.com");
        brand = add("/api/brands", Map.of("name", "Brand " + next()));
        color = add("/api/colors", Map.of("name", "Colour " + next()));
        car = add("/api/cars", carBody("PLATE " + next(), "35.50"));
    }

    // ---------------------------------------------------------------- signing in

    @Test
    void aValidTokenReachesTheController() throws Exception {
        call(get("/api/customers/me"), anna, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Anna"));
    }

    @Test
    void aBrokenTokenIsRefused() throws Exception {
        call(get("/api/rentals"), anna + "x", null)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Please sign in first."));
    }

    @Test
    void theWrongPasswordIsRefused() throws Exception {
        call(post("/api/auth/login"), null, Map.of("email", "admin@example.com", "password", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void theEmailAddressIgnoresCapitals() throws Exception {
        assertThat(login("ADMIN@Example.com", "admin-for-tests")).isNotBlank();
    }

    @Test
    void youMustBeEighteen() throws Exception {
        Map<String, Object> body = registration("young" + next() + "@example.com");
        body.put("birthDate", TODAY.minusYears(18).plusDays(1));
        call(post("/api/auth/register"), null, body).andExpect(status().isBadRequest());
        body.put("birthDate", TODAY.minusYears(18));
        call(post("/api/auth/register"), null, body).andExpect(status().isCreated());
    }

    @Test
    void anEmailAddressIsUsedOnce() throws Exception {
        Map<String, Object> body = registration("twice" + next() + "@example.com");
        call(post("/api/auth/register"), null, body).andExpect(status().isCreated());
        call(post("/api/auth/register"), null, body).andExpect(status().isConflict());
    }

    @Test
    void thePasswordHashNeverLeavesTheServer() throws Exception {
        String everyone = call(get("/api/customers?size=100"), admin, null)
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(everyone).contains("Anna").doesNotContainIgnoringCase("password").doesNotContain("$2a$");
    }

    @Test
    void customersCannotDoTheWorkOfAnAdmin() throws Exception {
        call(post("/api/brands"), anna, Map.of("name", "Mine")).andExpect(status().isForbidden());
        call(get("/api/customers"), anna, null).andExpect(status().isForbidden());
        call(get("/api/employees"), anna, null).andExpect(status().isForbidden());
        call(delete("/api/cars/" + car), anna, null).andExpect(status().isForbidden());
    }

    // ---------------------------------------------------------------- cars

    @Test
    void aCarGetsTheBrandAndTheColourThatWereAskedFor() throws Exception {
        call(get("/api/cars/" + car), null, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brand.id").value(brand))
                .andExpect(jsonPath("$.color.id").value(color));
    }

    @Test
    void aCarCanBeChangedAndKeepItsPlate() throws Exception {
        String plate = "KEEP " + next();
        int id = add("/api/cars", carBody(plate, "30.00"));
        call(put("/api/cars/" + id), admin, carBody(plate, "33.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dailyPrice").value(33.00));
    }

    @Test
    void twoCarsCannotShareAPlate() throws Exception {
        String plate = "SAME " + next();
        add("/api/cars", carBody(plate, "30.00"));
        call(post("/api/cars"), admin, carBody(plate.toLowerCase(java.util.Locale.ROOT), "30.00"))
                .andExpect(status().isConflict());
        call(put("/api/cars/" + car), admin, carBody(plate, "30.00")).andExpect(status().isConflict());
    }

    @Test
    void everyWrongFieldIsNamed() throws Exception {
        call(post("/api/cars"), admin, Map.of("model", "", "dailyPrice", -5))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.model").exists())
                .andExpect(jsonPath("$.fields.dailyPrice").exists())
                .andExpect(jsonPath("$.fields.brandId").exists());
    }

    @Test
    void aBrandNameExistsOnceWhateverItsCapitals() throws Exception {
        String name = "Unique " + next();
        int id = add("/api/brands", Map.of("name", name));
        call(post("/api/brands"), admin, Map.of("name", name.toUpperCase(java.util.Locale.ROOT)))
                .andExpect(status().isConflict());
        call(put("/api/brands/" + id), admin, Map.of("name", name)).andExpect(status().isOk());
    }

    @Test
    void aBrandWithCarsCannotBeDeleted() throws Exception {
        call(delete("/api/brands/" + brand), admin, null).andExpect(status().isConflict());
        call(delete("/api/cars/" + car), admin, null).andExpect(status().isNoContent());
        call(delete("/api/brands/" + brand), admin, null).andExpect(status().isNoContent());
        call(get("/api/brands/" + brand), null, null).andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------- rentals

    @Test
    void theServerWorksOutThePrice() throws Exception {
        call(post("/api/rentals"), anna, rental(10, 12))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.days").value(3))
                .andExpect(jsonPath("$.totalPrice").value(106.50));
    }

    @Test
    void anOldRentalKeepsItsPrice() throws Exception {
        int id = book(anna, 10, 12);
        call(put("/api/cars/" + car), admin, carBody("NEW " + next(), "99.00")).andExpect(status().isOk());
        call(get("/api/rentals/" + id), anna, null).andExpect(jsonPath("$.totalPrice").value(106.50));
    }

    @Test
    void theSameDaysCannotBeBookedTwice() throws Exception {
        book(anna, 10, 14);
        String ben = register("ben" + next() + "@example.com");
        call(post("/api/rentals"), ben, rental(14, 16)).andExpect(status().isConflict());
        call(post("/api/rentals"), ben, rental(8, 10)).andExpect(status().isConflict());
        call(post("/api/rentals"), ben, rental(11, 12)).andExpect(status().isConflict());
        call(post("/api/rentals"), ben, rental(5, 20)).andExpect(status().isConflict());
        call(post("/api/rentals"), ben, rental(15, 16)).andExpect(status().isCreated());
        call(post("/api/rentals"), ben, rental(8, 9)).andExpect(status().isCreated());
    }

    @Test
    void whenTwentyPeopleBookAtOnceOneOfThemGetsTheCar() throws Exception {
        Callable<Integer> attempt = () ->
                call(post("/api/rentals"), anna, rental(30, 35)).andReturn().getResponse().getStatus();
        List<Integer> answers = new ArrayList<>();
        try (var threads = Executors.newFixedThreadPool(20)) {
            for (Future<Integer> answer : threads.invokeAll(java.util.Collections.nCopies(20, attempt))) {
                answers.add(answer.get());
            }
        }
        assertThat(answers).filteredOn(answer -> answer == 201).hasSize(1);
        assertThat(answers).filteredOn(answer -> answer == 409).hasSize(19);
    }

    @Test
    void theDatabaseItselfRefusesADoubleBooking() throws Exception {
        int id = book(anna, 10, 14);
        String copy = """
                INSERT INTO rentals (car_id, customer_id, start_date, end_date, daily_price, total_price)
                SELECT car_id, customer_id, end_date, end_date + 1, daily_price, total_price FROM rentals WHERE id = ?
                """;
        assertThatThrownBy(() -> sql.update(copy, id))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("rentals_no_double_booking");
    }

    @Test
    void theSearchHidesCarsThatAreTaken() throws Exception {
        book(anna, 10, 14);
        String search = "/api/cars?brandId=" + brand + "&from=%s&to=%s";
        call(get(search.formatted(day(14), day(20))), null, null).andExpect(jsonPath("$.items", hasSize(0)));
        call(get(search.formatted(day(15), day(20))), null, null)
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].id").value(car));
        call(get("/api/cars?from=" + day(3)), null, null).andExpect(status().isBadRequest());
    }

    @Test
    void cancellingFreesTheDays() throws Exception {
        int id = book(anna, 10, 14);
        call(delete("/api/rentals/" + id), anna, null).andExpect(status().isNoContent());
        call(get("/api/cars/" + car + "/booked"), null, null).andExpect(jsonPath("$", hasSize(0)));
        call(post("/api/rentals"), anna, rental(10, 14)).andExpect(status().isCreated());
        call(get("/api/rentals/" + id), anna, null).andExpect(jsonPath("$.cancelled").value(true));
    }

    @Test
    void aRentalThatHasStartedCannotBeCancelled() throws Exception {
        int id = book(anna, 0, 2);
        call(delete("/api/rentals/" + id), anna, null).andExpect(status().isConflict());
    }

    @Test
    void theDatesMustMakeSense() throws Exception {
        call(post("/api/rentals"), anna, rental(-1, 2)).andExpect(status().isBadRequest());
        call(post("/api/rentals"), anna, rental(5, 4)).andExpect(status().isBadRequest());
    }

    @Test
    void customersOnlySeeTheirOwnRentals() throws Exception {
        int id = book(anna, 10, 14);
        String ben = register("ben" + next() + "@example.com");
        call(get("/api/rentals/" + id), ben, null).andExpect(status().isNotFound());
        call(delete("/api/rentals/" + id), ben, null).andExpect(status().isNotFound());
        call(get("/api/rentals"), ben, null).andExpect(jsonPath("$.items", hasSize(0)));
        call(get("/api/rentals"), anna, null).andExpect(jsonPath("$.items[*].id", hasItem(id)));
        call(get("/api/rentals?size=100"), admin, null).andExpect(jsonPath("$.items[*].id", hasItem(id)));
    }

    @Test
    void anAdminChoosesWhoHandsOverTheCar() throws Exception {
        int department = add("/api/departments", Map.of("name", "Department " + next()));
        int employee = add("/api/employees",
                Map.of("firstName", "Eva", "lastName", "Muller", "departmentId", department));
        int id = book(anna, 10, 14);
        Map<String, Object> body = Map.of("employeeId", employee);
        call(put("/api/rentals/" + id + "/employee"), anna, body).andExpect(status().isForbidden());
        call(put("/api/rentals/" + id + "/employee"), admin, body)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeId").value(employee));
        call(get("/api/employees"), admin, null).andExpect(jsonPath("$[*].id", hasItem(employee)));
    }

    @Test
    void theDocumentationIsOpenAndHidesTheSignedInUser() throws Exception {
        call(get("/v3/api-docs"), null, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/rentals'].post").exists())
                .andExpect(jsonPath("$.paths['/api/rentals'].get.parameters[*].name", not(hasItem("user"))));
    }

    // ---------------------------------------------------------------- helpers

    private ResultActions call(MockHttpServletRequestBuilder request, String token, Object body) throws Exception {
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
        }
        return mvc.perform(request);
    }

    private JsonNode read(ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsString());
    }

    private int add(String path, Object body) throws Exception {
        return read(call(post(path), admin, body).andExpect(status().isCreated())).get("id").asInt();
    }

    private int book(String token, int from, int to) throws Exception {
        return read(call(post("/api/rentals"), token, rental(from, to)).andExpect(status().isCreated()))
                .get("id").asInt();
    }

    private String register(String email) throws Exception {
        return read(call(post("/api/auth/register"), null, registration(email)).andExpect(status().isCreated()))
                .get("token").asText();
    }

    private String login(String email, String password) throws Exception {
        return read(call(post("/api/auth/login"), null, Map.of("email", email, "password", password))
                .andExpect(status().isOk())).get("token").asText();
    }

    private static Map<String, Object> registration(String email) {
        return new HashMap<>(Map.of("firstName", "Anna", "lastName", "Weber", "birthDate", "1995-04-12",
                "email", email, "password", "a-long-password"));
    }

    private Map<String, Object> carBody(String plate, String price) {
        return Map.of("model", "Clio", "licencePlate", plate, "dailyPrice", price, "brandId", brand, "colorId", color);
    }

    private Map<String, Object> rental(int from, int to) {
        return Map.of("carId", car, "startDate", day(from), "endDate", day(to));
    }

    private static String day(int fromToday) {
        return TODAY.plusDays(fromToday).toString();
    }

    private static int next() {
        return COUNTER.incrementAndGet();
    }
}
