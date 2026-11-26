package com.sabre.profilesui.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.util.ArrayList;
import java.util.List;

public class LocationList {
    private static final List<String> CATEGORIES = List.of("hotel", "air", "rail", "car");

    private final Page page;

    public LocationList(Page page) {
        this.page = page;
    }

    public LocationCategory category(String name) {
        validateCategory(name);
        return new LocationCategory(page, name);
    }

    public LocationList selectOnlyCategory(String selectedCategory) {
        validateCategory(selectedCategory);
        for (String category : CATEGORIES) {
            LocationCategory filter = category(category);
            if (category.equals(selectedCategory)) {
                filter.select();
            } else {
                filter.clear();
            }
        }
        return this;
    }

    public void waitForOnlyCategory(String selectedCategory) {
        validateCategory(selectedCategory);
        String expectedLabel = "Category: " + selectedCategory.toUpperCase();
        page.waitForFunction(
                "expectedLabel => {" +
                        "const locations = Array.from(document.querySelectorAll('.searchResultList .location'))" +
                        ".filter(location => {" +
                        "const style = window.getComputedStyle(location);" +
                        "return style.display !== 'none' && style.visibility !== 'hidden' && location.getClientRects().length > 0;" +
                        "});" +
                        "return locations.length > 0 && locations.every(location => {" +
                        "const category = location.querySelector('.category');" +
                        "return category && category.textContent.trim() === expectedLabel;" +
                        "});" +
                        "}",
                expectedLabel);
    }

    public List<String> visibleCategoryLabels() {
        Locator locations = page.locator(".searchResultList .location:visible");
        List<String> labels = new ArrayList<>();
        for (int index = 0; index < locations.count(); index++) {
            labels.add(locations.nth(index).locator(".category").textContent().trim());
        }
        return labels;
    }

    public void openFirstOrderForm() {
        page.locator(".searchResultList .location:visible").first()
                .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Order"))
                .click();
    }

    private void validateCategory(String category) {
        if (!CATEGORIES.contains(category)) {
            throw new IllegalArgumentException("Unknown location category: " + category);
        }
    }
}