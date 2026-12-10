package com.incubyte.ticket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.incubyte.ticket.event.Event;
import com.incubyte.ticket.event.EventCategory;
import com.incubyte.ticket.event.EventRepository;
import com.incubyte.ticket.booking.BookingRepository;
import com.incubyte.ticket.user.AppUser;
import com.incubyte.ticket.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:api-security;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.open-in-view=false",
        "app.jwt.secret=integration-test-secret-key-must-be-at-least-32-bytes-long"
})
@AutoConfigureMockMvc
class ApiSecurityIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @Autowired BookingRepository bookings;
    @Autowired EventRepository events;
    @Autowired PasswordEncoder encoder;

    @BeforeEach
    void resetDatabase() {
        bookings.deleteAll();
        events.deleteAll();
        users.deleteAll();
        users.save(new AppUser("Admin", "admin@example.com", encoder.encode("admin-password"), "ADMIN"));
        users.save(new AppUser("Regular", "user@example.com", encoder.encode("user-password"), "USER"));
        events.save(new Event("FUTURE-1", "Future Concert", "Main Hall", EventCategory.CONCERT,
                LocalDateTime.now().plusDays(10), new BigDecimal("25.00"), 20, "Test event"));
    }

    @Test
    void registrationCreatesUserRoleAndRejectsDuplicateEmail() throws Exception {
        String payload = "{\"name\":\"New Person\",\"email\":\"new@example.com\",\"password\":\"password123\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role", is("USER")))
                .andExpect(jsonPath("$.token").isNotEmpty());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isConflict());
    }

    @Test
    void loginRejectsWrongPasswordAndPublicEventDiscoveryNeedsNoToken() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"user@example.com\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/events")).andExpect(status().isOk()).andExpect(jsonPath("$[0].name", is("Future Concert")));
    }

    @Test
    void adminEventManagementRejectsAnonymousAndRegularUsersButAllowsAdmin() throws Exception {
        String payload = "{\"eventCode\":\"NEW-1\",\"name\":\"New Show\",\"venue\":\"Studio\",\"category\":\"THEATRE\",\"dateTime\":\"" +
                LocalDateTime.now().plusDays(30).withNano(0) + "\",\"ticketPrice\":\"40.00\",\"seatsAvailable\":10,\"description\":\"stage\"}";

        mvc.perform(post("/api/events").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/events").header("Authorization", "Bearer " + token("user@example.com", "user-password"))
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/events").header("Authorization", "Bearer " + token("admin@example.com", "admin-password"))
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventCode", is("NEW-1")));
    }

    @Test
    void bookingAndBookingHistoryRequireAuthentication() throws Exception {
        long eventId = events.findByEventCodeIgnoreCase("FUTURE-1").orElseThrow().getId();
        mvc.perform(post("/api/events/{id}/book", eventId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\":1}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/bookings/me")).andExpect(status().isForbidden());
    }

    @Test
    void bookingCancellationIsOwnerOnlyRestoresSeatsAndCannotBeRepeated() throws Exception {
        long eventId = events.findByEventCodeIgnoreCase("FUTURE-1").orElseThrow().getId();
        String ownerToken = token("user@example.com", "user-password");
        String anotherToken = token("admin@example.com", "admin-password");
        String bookingBody = mvc.perform(post("/api/events/{id}/book", eventId)
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"tickets\":3}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.totalPrice", is(75.0)))
                .andReturn().getResponse().getContentAsString();
        long bookingId = json.readTree(bookingBody).get("id").asLong();

        mvc.perform(post("/api/bookings/{id}/cancel", bookingId)
                        .header("Authorization", "Bearer " + anotherToken))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/bookings/{id}/cancel", bookingId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status", is("CANCELLED")));
        mvc.perform(post("/api/bookings/{id}/cancel", bookingId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isConflict());
        org.junit.jupiter.api.Assertions.assertEquals(20,
                events.findByEventCodeIgnoreCase("FUTURE-1").orElseThrow().getSeatsAvailable());
    }

    @Test
    void searchFiltersPublicEventsAndRejectsReversedPriceRange() throws Exception {
        mvc.perform(get("/api/events/search").param("category", "CONCERT").param("minPrice", "20").param("maxPrice", "30"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].eventCode", is("FUTURE-1")));
        mvc.perform(get("/api/events/search").param("minPrice", "40").param("maxPrice", "10"))
                .andExpect(status().isBadRequest());
    }

    private String token(String email, String password) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode parsed = json.readTree(body);
        return parsed.get("token").asText();
    }
}
