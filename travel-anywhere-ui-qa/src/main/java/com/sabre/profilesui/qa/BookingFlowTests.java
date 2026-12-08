package com.sabre.profilesui.qa;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.sabre.profilesui.qa.pages.BookingData;
import com.sabre.profilesui.qa.pages.BookingsPage;
import com.sabre.profilesui.qa.pages.HeaderNav;
import com.sabre.profilesui.qa.pages.ReservationFormPage;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 *System (end-to-end) tests: UI + backend + Sabre API.
 */
public class BookingFlowTests extends PlaywrightRunner {
    private static final String APP_URL = "http://localhost:3000/";

    @Test
    public void shouldCreateBookingAndShowItOnBookingsPage() {
        BookingData booking = BookingData.valid();
        ReservationFormPage form = openOrderFormForFirstHotel();
        String hotelName = form.hotelName().textContent().trim();

        form.fill(booking).submit();

        assertThat(page).hasURL(Pattern.compile(".*/bookings$"));
        BookingsPage bookingsPage = new BookingsPage(page).waitForLoaded();
        var savedBooking = bookingsPage.bookingWithEmail(booking.email());
        assertThat(savedBooking).hasCount(1);
        assertThat(savedBooking.locator(".hotelName")).hasText(hotelName);
        assertThat(savedBooking).containsText("Booked by " + booking.firstName() + " " + booking.lastName()
                + ", email: " + booking.email());
        assertThat(savedBooking).containsText("From: " + booking.startDate() + " to: " + booking.endDate()
                + ", for " + booking.numberOfGuests() + " guests");
    }

    @Test
    public void shouldRejectOverlappingBookingForSameEmail() {
        BookingData booking = BookingData.valid();
        openOrderFormForFirstHotel().fill(booking).submit();
        assertThat(page).hasURL(Pattern.compile(".*/bookings$"));

        page.navigate(APP_URL);
        ReservationFormPage secondForm = openOrderFormForFirstHotel();
        secondForm.fill(booking).submit();

        assertThat(secondForm.formAlert()).hasText("Error! Error during booking creation.");
        assertThat(page).hasURL(Pattern.compile(".*/form/.+"));
        assertThat(new BookingsPage(page).open().bookingWithEmail(booking.email())).hasCount(1);
    }

    @Test
    public void shouldNotShowBookingsToUnauthenticatedUser() {
        BookingData booking = BookingData.valid();
        openOrderFormForFirstHotel().fill(booking).submit();
        assertThat(page).hasURL(Pattern.compile(".*/bookings$"));

        BrowserContext anonymousContext = browser.newContext();
        try {
            Page anonymousPage = anonymousContext.newPage();
            BookingsPage anonymousBookings = new BookingsPage(anonymousPage).open();

            SoftAssert softAssert = new SoftAssert();
            softAssert.assertEquals(anonymousBookings.bookingWithEmail(booking.email()).count(), 0,
                    "Bookings must not be visible without logging in");
            softAssert.assertFalse(new HeaderNav(anonymousPage).bookingsLink().isVisible(),
                    "The Bookings link must be available only for authenticated users");
            softAssert.assertAll();
        } finally {
            anonymousContext.close();
        }
    }

    private ReservationFormPage openOrderFormForFirstHotel() {
        mainPage.loadLocationResults().openFirstOrderForm();
        return new ReservationFormPage(page).waitForHotelDetails();
    }
}
