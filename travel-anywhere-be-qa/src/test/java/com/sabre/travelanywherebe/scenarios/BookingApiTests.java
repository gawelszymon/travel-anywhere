package com.sabre.travelanywherebe.scenarios;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class BookingApiTests {

    private static final String BOOKING_URL = "http://localhost:8080/booking";

    private static String uniqueEmail() {
        return "fNamelName-" + UUID.randomUUID() + "@mail.com";
    }

    private static String bookingJson(String email, LocalDate birthDate, LocalDate start, LocalDate end, int guests) {
        return """
                {
                  "hotelId": "12334",
                  "hotelName": "hotel",
                  "firstName": "fName",
                  "lastName": "lName",
                  "birthDate": "%s",
                  "email": "%s",
                  "startDate": "%s",
                  "endDate": "%s",
                  "numberOfGuests": %d
                }""".formatted(birthDate, email, start, end, guests);
    }

    private static Response postBooking(String body) {
        return RestAssured.given().contentType(ContentType.JSON).body(body).post(BOOKING_URL);
    }

    @Test(description = "happy path: created booking can be found with GET /booking")
    public void testCreateBookingHappyPath() {
        String email = uniqueEmail();
        LocalDate today = LocalDate.now();

        Response created = postBooking(bookingJson(email, LocalDate.of(1990, 1, 1), today.plusDays(10), today.plusDays(15), 2));
        assertEquals(created.getStatusCode(), 200);
        assertTrue(created.getBody().asString().contains("Booking created successfully"));

        Response list = RestAssured.get(BOOKING_URL);
        assertEquals(list.getStatusCode(), 200);
        assertTrue(list.jsonPath().getList("email").contains(email), "created booking should be listed");
    }

    @Test(description = "edge case: number of guests outside of 1..10 is rejected with 400")
    public void testGuestsOutOfRangeIsRejected() {
        LocalDate today = LocalDate.now();
        for (int guests : new int[]{0, 11}) {
            Response response = postBooking(bookingJson(uniqueEmail(), LocalDate.of(1990, 1, 1), today.plusDays(10), today.plusDays(15), guests));
            assertEquals(response.getStatusCode(), 400, "guests = " + guests);
        }
    }

    @Test(description = "edge case: second booking for the same e-mail in overlapping days gives 409")
    public void testOverlappingBookingForSameUserIsRejected() {
        String email = uniqueEmail();
        LocalDate today = LocalDate.now();
        LocalDate birthDate = LocalDate.of(1990, 1, 1);

        assertEquals(postBooking(bookingJson(email, birthDate, today.plusDays(10), today.plusDays(15), 2)).getStatusCode(), 200);

        assertEquals(postBooking(bookingJson(email, birthDate, today.plusDays(12), today.plusDays(20), 2)).getStatusCode(), 409);
    }

    @Test(description = "edge case: birth date in the future is rejected with 400 (requirement: birth date must be in the past)")
    public void testBirthDateInTheFutureIsRejected() {
        // defect BE-2
        LocalDate today = LocalDate.now();
        Response response = postBooking(bookingJson(uniqueEmail(), today.plusYears(5), today.plusDays(10), today.plusDays(15), 2));
        assertEquals(response.getStatusCode(), 400);
    }
}
