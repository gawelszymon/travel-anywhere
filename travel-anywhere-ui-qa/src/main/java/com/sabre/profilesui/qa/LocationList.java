package com.sabre.profilesui.qa;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.List;

public class LocationList {
    private final Locator locator;
    private final Page page;

    public LocationList(Page page){
        this.page = page;
        this.locator = page.locator(".location");
    }

    public LocationList waitForFirstLocation() {
        locator.first().waitFor();
        return this;
    }

    public List<Locator> getAll() {
        return locator.all();
    }

    public Locator getCategoryLabel(Locator location) {
        return location.locator(".category");
    }

    public Locator getActionButton(Locator location) {
        return location.locator(".btn");
    }

    public LocationList selectOnlyCategory(Category selectedCategory) {
        for (Category category : Category.values()) {
            if (category != selectedCategory) {
                uncheckCategory(category);
            }
        }
        checkCategory(selectedCategory);
        return this;
    }

    public LocationList uncheckAllCategories() {
        for (Category category : Category.values()) {
            uncheckCategory(category);
        }
        return this;
    }

    public Locator getLocationsLocator() {
        return locator;
    }

    private void checkCategory(Category category) {
        page.locator("input[name=\"" + category.getInputName() + "\"]").check();
    }

    private void uncheckCategory(Category category) {
        page.locator("input[name=\"" + category.getInputName() + "\"]").uncheck();
    }
}
