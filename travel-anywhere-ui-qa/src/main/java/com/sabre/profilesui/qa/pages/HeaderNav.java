package com.sabre.profilesui.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class HeaderNav {
    private final Page page;

    public HeaderNav(Page page) {
        this.page = page;
    }

    public Locator loginLink() {
        return link("Login");
    }

    public Locator signOutLink() {
        return link("Sign out");
    }

    public Locator bookingsLink() {
        return link("Bookings");
    }

    private Locator link(String name) {
        return page.locator("nav").getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName(name).setExact(true));
    }
}
