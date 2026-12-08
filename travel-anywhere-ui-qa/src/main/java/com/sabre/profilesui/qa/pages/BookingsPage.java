package com.sabre.profilesui.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class BookingsPage {
    private static final String BOOKINGS_URL = "http://localhost:3000/bookings";

    private final Page page;

    public BookingsPage(Page page) {
        this.page = page;
    }

    public BookingsPage open() {
        page.navigate(BOOKINGS_URL);
        return waitForLoaded();
    }

    public BookingsPage waitForLoaded() {
        page.locator("h1:has-text('Bookings'), .alert-heading").first().waitFor();
        return this;
    }

    public Locator bookings() {
        return page.locator(".list-group-item");
    }

    public Locator bookingWithEmail(String email) {
        return bookings().filter(new Locator.FilterOptions().setHasText("email: " + email));
    }
}
