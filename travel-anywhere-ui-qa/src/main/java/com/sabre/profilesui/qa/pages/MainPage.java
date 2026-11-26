package com.sabre.profilesui.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

public class MainPage {
    private final Page page;

    public MainPage(Page page) {
        this.page = page;
    }

    public LocationList loadLocationResults() {
        Locator map = page.locator(".leaflet-container").first();
        map.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        map.click();

        Locator firstResult = page.locator(".searchResultList .location").first();
        firstResult.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        return new LocationList(page);
    }
}