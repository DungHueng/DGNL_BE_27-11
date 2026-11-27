package vn.rikkei.cinemabox.customer;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    void createsCustomerAndDefaultsMemberLevel() throws Exception {
        String email = uniqueEmail();
        mvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Test Customer","email":"%s","phone":"0912345678","memberLevel":"GOLD"}
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.fullName").value("Test Customer"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.phone").value("0912345678"))
                .andExpect(jsonPath("$.memberLevel").value("GOLD"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        String defaultLevelEmail = uniqueEmail();
        mvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Default Level","email":"%s"}
                                """.formatted(defaultLevelEmail)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.memberLevel").value("STANDARD"))
                .andExpect(jsonPath("$.phone").doesNotExist());
    }

    @Test
    void rejectsInvalidCustomerFieldsWithoutPersisting() throws Exception {
        List<InvalidCustomer> invalidCustomers = List.of(
                new InvalidCustomer("{\"fullName\":\"\",\"email\":\"a@example.com\"}", "fullName", "a@example.com"),
                new InvalidCustomer("{\"fullName\":\"   \",\"email\":\"b@example.com\"}", "fullName", "b@example.com"),
                new InvalidCustomer("{\"fullName\":\"" + "x".repeat(101)
                        + "\",\"email\":\"c@example.com\"}", "fullName", "c@example.com"),
                new InvalidCustomer("{\"fullName\":\"Test\",\"email\":\"invalid\"}", "email", "invalid"),
                new InvalidCustomer("{\"fullName\":\"Test\",\"email\":\"" + "a".repeat(140)
                        + "@example.com\"}", "email", "a".repeat(140) + "@example.com"),
                new InvalidCustomer("{\"fullName\":\"Test\",\"email\":\"d@example.com\",\"phone\":\"123\"}",
                        "phone", "d@example.com"),
                new InvalidCustomer("{\"fullName\":\"Test\",\"email\":\"e@example.com\",\"phone\":\"1912345678\"}",
                        "phone", "e@example.com"),
                new InvalidCustomer("{\"fullName\":\"Test\",\"email\":\"f@example.com\",\"memberLevel\":\"VIP\"}",
                        "memberLevel", "f@example.com"));

        for (InvalidCustomer invalid : invalidCustomers) {
            mvc.perform(post("/api/customers")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalid.body()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.details[*].field", hasItem(invalid.field())));
            org.junit.jupiter.api.Assertions.assertFalse(customerRepository.existsByEmail(invalid.email()));
        }
    }

    @Test
    void reportsDuplicateAndMalformedBodyAsBadRequestErrors() throws Exception {
        mvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Duplicate","email":"an.nguyen@example.com"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("CONFLICT"));

        mvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }

    @Test
    void getsCustomerAndReturnsNotFoundForUnknownId() throws Exception {
        mvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Nguyễn Văn An"))
                .andExpect(jsonPath("$.email").value("an.nguyen@example.com"));

        mvc.perform(get("/api/customers/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void returnsSortedPagedCustomersAndHandlesInvalidParameters() throws Exception {
        MvcResult defaultPage = mvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(8)))
                .andReturn();
        List<Integer> ids = readIds(defaultPage);
        List<Integer> sortedIds = new ArrayList<>(ids);
        sortedIds.sort(Integer::compareTo);
        org.junit.jupiter.api.Assertions.assertEquals(sortedIds, ids);

        mvc.perform(get("/api/customers").param("page", "0").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.content.length()", is(5)));
        mvc.perform(get("/api/customers").param("page", "100").param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", empty()))
                .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(8)))
                .andExpect(jsonPath("$.totalPages", greaterThanOrEqualTo(1)));

        assertBadPageParameter("page", "-1");
        assertBadPageParameter("size", "0");
        assertBadPageParameter("size", "51");
        assertBadPageParameter("page", "not-a-number");
        assertBadPageParameter("size", "not-a-number");
    }

    private void assertBadPageParameter(String parameter, String value) throws Exception {
        mvc.perform(get("/api/customers").param(parameter, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }

    private List<Integer> readIds(MvcResult result) throws Exception {
        com.fasterxml.jackson.databind.JsonNode content = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(result.getResponse().getContentAsString())
                .get("content");
        List<Integer> ids = new ArrayList<>();
        content.forEach(customer -> ids.add(customer.get("id").asInt()));
        return ids;
    }

    private String uniqueEmail() {
        return UUID.randomUUID() + "@example.com";
    }

    private record InvalidCustomer(String body, String field, String email) {
    }
}
