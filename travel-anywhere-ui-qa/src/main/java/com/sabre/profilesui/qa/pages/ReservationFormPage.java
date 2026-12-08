package com.sabre.profilesui.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.time.LocalDate;

public class ReservationFormPage {
    private final Page page;

    public ReservationFormPage(Page page) {
        this.page = page;
    }

    /** The form is usable only after hotel details are loaded (the hotel name is sent to the backend). */
    public ReservationFormPage waitForHotelDetails() {
        hotelName().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        return this;
    }

    public Locator hotelName() {
        return page.locator(".hotelName");
    }

    public ReservationFormPage fillFirstName(String value) {
        textbox("First name").fill(value);
        return this;
    }

    public ReservationFormPage fillLastName(String value) {
        textbox("Last name").fill(value);
        return this;
    }

    public ReservationFormPage fillBirthDate(LocalDate value) {
        textbox("Birth Date").fill(value.toString());
        return this;
    }

    public ReservationFormPage fillEmail(String value) {
        textbox("Email").fill(value);
        return this;
    }

    public ReservationFormPage fillStartDate(LocalDate value) {
        textbox("Start Date").fill(value.toString());
        return this;
    }

    public ReservationFormPage fillEndDate(LocalDate value) {
        textbox("End Date").fill(value.toString());
        return this;
    }

    public ReservationFormPage fillNumberOfGuests(String value) {
        page.getByRole(AriaRole.SPINBUTTON, new Page.GetByRoleOptions().setName("Number Of Guests")).fill(value);
        return this;
    }

    public ReservationFormPage fill(BookingData booking) {
        return fillFirstName(booking.firstName())
                .fillLastName(booking.lastName())
                .fillBirthDate(booking.birthDate())
                .fillEmail(booking.email())
                .fillStartDate(booking.startDate())
                .fillEndDate(booking.endDate())
                .fillNumberOfGuests(String.valueOf(booking.numberOfGuests()));
    }

    public void submit() {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Submit")).click();
    }

    public Locator fieldError(String groupClass) {
        return page.locator("." + groupClass + " .invalid-feedback");
    }

    public Locator fieldInput(String groupClass) {
        return page.locator("." + groupClass + " .form-control");
    }

    /** Error returned after the backend rejected the booking. */
    public Locator formAlert() {
        return page.locator(".alert-danger .alert-heading");
    }

    public void waitForSubmitResult() {
        page.waitForFunction("() => location.pathname === '/bookings'"
                + " || document.querySelector('.is-invalid') !== null"
                + " || document.querySelector('.alert-danger') !== null");
    }

    private Locator textbox(String name) {
        return page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName(name).setExact(true));
    }
}
