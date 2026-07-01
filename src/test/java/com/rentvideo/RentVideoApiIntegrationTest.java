package com.rentvideo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentvideo.rental.RentalRepository;
import com.rentvideo.user.UserRepository;
import com.rentvideo.video.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:rentvideo;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
@AutoConfigureMockMvc
class RentVideoApiIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired RentalRepository rentalRepository;
    @Autowired VideoRepository videoRepository;
    @Autowired UserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        rentalRepository.deleteAll();
        videoRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void completeAuthenticationAuthorizationAndRentalFlow() throws Exception {
        register("customer@example.com", null);
        register("admin@example.com", "ADMIN");
        String customerToken = login("customer@example.com");
        String adminToken = login("admin@example.com");

        mockMvc.perform(post("/videos")
                        .header(HttpHeaders.AUTHORIZATION, bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(videoJson("Forbidden", "Director", "Drama")))
                .andExpect(status().isForbidden());

        long first = createVideo(adminToken, "Arrival");
        long second = createVideo(adminToken, "Dune");
        long third = createVideo(adminToken, "Sicario");

        mockMvc.perform(get("/videos").header(HttpHeaders.AUTHORIZATION, bearer(customerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        rent(customerToken, first, 200);
        rent(customerToken, second, 200);
        rent(customerToken, third, 409);

        mockMvc.perform(post("/books/{id}/return", first)
                        .header(HttpHeaders.AUTHORIZATION, bearer(customerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        rent(customerToken, third, 200);
    }

    private void register(String email, String role) throws Exception {
        String roleField = role == null ? "" : ",\"role\":\"" + role + "\"";
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"strong-pass\"," +
                                "\"firstName\":\"Test\",\"lastName\":\"User\"" + roleField + "}"))
                .andExpect(status().isCreated());
    }

    private String login(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .header(HttpHeaders.AUTHORIZATION,
                                "Basic " + HttpHeaders.encodeBasicAuth(email, "strong-pass", null)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    private long createVideo(String token, String title) throws Exception {
        MvcResult result = mockMvc.perform(post("/videos")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(videoJson(title, "Director", "Drama")))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("id").asLong();
    }

    private void rent(String token, long videoId, int expectedStatus) throws Exception {
        mockMvc.perform(post("/videos/{id}/rent", videoId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().is(expectedStatus));
    }

    private String videoJson(String title, String director, String genre) {
        return "{\"title\":\"" + title + "\",\"director\":\"" + director +
                "\",\"genre\":\"" + genre + "\"}";
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
