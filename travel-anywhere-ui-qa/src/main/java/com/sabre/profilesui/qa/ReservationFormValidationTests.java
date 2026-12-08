package com.sabre.profilesui.qa;

import com.sabre.profilesui.qa.pages.BookingData;
import com.sabre.profilesui.qa.pages.ReservationFormPage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * System tests of the hotel reservation form, focused on boundary values
 */
public class ReservationFormValidationTests extends PlaywrightRunner {
    private static final Pattern IS_INVALID = Pattern.compile("\\bis-invalid\\b");

    private ReservationFormPage form;

    @BeforeMethod
    public void openReservationForm() {
        mainPage.loadLocationResults().openFirstOrderForm();
        form = new ReservationFormPage(page).waitForHotelDetails();
    }

    @DataProvider
    public Object[][] numberOfGuests() {
        return new Object[][]{
                {"0", "At least one guest is required"},
                {"1", null},
                {"10", null},
                {"11", "Max 10 guests"},
        };
    }

    @Test(dataProvider = "numberOfGuests")
    public void shouldValidateNumberOfGuestsRange(String guests, String expectedError) {
        form.fillNumberOfGuests(guests).submit();
        // The other fields are empty, so the form is not sent;
        assertThat(form.fieldError("firstNameGroup")).hasText("First name is required");

        if (expectedError == null) {
            assertThat(form.fieldInput("numberOfGuestsGroup")).not().hasClass(IS_INVALID);
        } else {
            assertThat(form.fieldError("numberOfGuestsGroup")).hasText(expectedError);
        }
    }

    @Test
    public void shouldRejectEndDateEqualToStartDate() {
        LocalDate date = LocalDate.now().plusDays(30);
        // All other fields must be valid
        form.fill(BookingData.valid().withDates(date, date)).submit();
        form.waitForSubmitResult();

        assertThat(form.fieldError("endDateGroup")).hasText("End date must be after start date");
    }

    @Test
    public void shouldAcceptStartDateToday() {
        LocalDate today = LocalDate.now();
        form.fill(BookingData.valid().withDates(today, today.plusDays(2))).submit();
        form.waitForSubmitResult();

        assertThat(form.fieldInput("startDateGroup")).not().hasClass(IS_INVALID);
        assertThat(page).hasURL(Pattern.compile(".*/bookings$"));
    }
}
