package com.sabre.travelanywherebe;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests (BE) - controller + validators + generated model + Spring MVC
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static String body(String email, LocalDate start, LocalDate end, String lastName, int guests) {
        return """
                {"hotelId":"12334","hotelName":"Hotel",
                 "firstName":"fName","lastName":"%s","birthDate":"1990-01-01","email":"%s",
                 "startDate":"%s","endDate":"%s","numberOfGuests":%d}
                """.formatted(lastName, email, start, end, guests);
    }

    private static LocalDate in(int days) {
        return LocalDate.now().plusDays(days);
    }

    @Test
    @DisplayName("happy path: created booking is returned by GET /booking")
    void createdBookingIsListed() throws Exception {
        mockMvc.perform(post("/booking").contentType(MediaType.APPLICATION_JSON)
                        .content(body("fname@mail.com", in(10), in(15), "lName", 2)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Booking created successfully")));

        mockMvc.perform(get("/booking").param("name", "lName"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.email=='fname@mail.com')]").exists());
    }

    @Test
    @DisplayName("edge: overlapping dates for the same e-mail -> 409 Conflict")
    void overlappingBookingForSameEmailIsRejected() throws Exception {
        String email = "fname@mail.com";
        mockMvc.perform(post("/booking").contentType(MediaType.APPLICATION_JSON)
                        .content(body(email, in(20), in(25), "lName", 2)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/booking").contentType(MediaType.APPLICATION_JSON)
                        .content(body(email, in(22), in(30), "lName", 2)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("edge: lastName longer than 32 chars and guests > 10 -> 400 Bad Request")
    void fieldLimitsAreEnforced() throws Exception {
        // lastName max 32
        mockMvc.perform(post("/booking").contentType(MediaType.APPLICATION_JSON)
                        .content(body("fName@mail.com", in(10), in(15), "Asssdsdfdfkkfskfksdjksdksdsndjsndjsbdsbdhsbdbjsdjsndsndsss", 2)))
                .andExpect(status().isBadRequest());

        // guests max 10
        mockMvc.perform(post("/booking").contentType(MediaType.APPLICATION_JSON)
                        .content(body("fname@mail.com", in(10), in(15), "lName", 11)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("contract: POST /booking answers with JSON {\"id\": ...} as in booking-api.yml")
    void createBookingResponseMatchesOpenApiContract() throws Exception {
        // defect BE-1 
        mockMvc.perform(post("/booking").contentType(MediaType.APPLICATION_JSON)
                        .content(body("fname@mail.com", in(40), in(45), "lName", 2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNotEmpty());
    }
}
