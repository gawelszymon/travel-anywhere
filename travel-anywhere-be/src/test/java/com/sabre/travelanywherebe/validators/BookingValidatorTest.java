package com.sabre.travelanywherebe.validators;

import com.sabre.academy.booking.model.CreateBookingRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests (BE)
 */
class BookingValidatorTest {

    // base valid request
    private static CreateBookingRequest validRequest() {
        return new CreateBookingRequest(
                "12334", "Hotel name", "fName", "lName",
                LocalDate.of(1990, 1, 1), "fNamelName@mail.com",
                LocalDate.now().plusDays(10), LocalDate.now().plusDays(15), 2);
    }

    // expects 400 + message
    private static void assertBadRequest(CreateBookingRequest request, String expectedReason) {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> BookingValidator.validateCreateBookingRequest(request, List.of()));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals(expectedReason, ex.getReason());
    }

    @Test
    @DisplayName("happy path: valid request passes validation")
    void validRequestPassesValidation() {
        assertDoesNotThrow(() -> BookingValidator.validateCreateBookingRequest(validRequest(), List.of()));
    }

    @Test
    @DisplayName("boundary: start date = today is accepted ('today or in the future')")
    void startDateToday_isAccepted() {
        CreateBookingRequest request = validRequest();
        request.setStartDate(LocalDate.now());
        assertDoesNotThrow(() -> BookingValidator.validateCreateBookingRequest(request, List.of()));
    }

    @Test
    @DisplayName("boundary: end date equal to start date is rejected ('must be after start date')")
    void endDateEqualToStartDate_isRejected() {
        // same day is not "after"
        CreateBookingRequest request = validRequest();
        request.setEndDate(request.getStartDate());
        assertBadRequest(request, "End date must be after start date");
    }

    @Test
    @DisplayName("negative: start date in the past is rejected")
    void startDateInThePast_isRejected() {
        // yesterday
        CreateBookingRequest request = validRequest();
        request.setStartDate(LocalDate.now().minusDays(1));
        assertBadRequest(request, "Start date must be today or in the future");
    }
}
