package com.sabre.profilesui.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class LocationCategory {
    private final Locator checkbox;

    public LocationCategory(Page page, String name) {
        checkbox = page.locator("input[name=\"" + name + "\"]");
    }

    public boolean isSelected() {
        return checkbox.isChecked();
    }

    public void select() {
        if (!isSelected()) {
            checkbox.check();
        }
    }

    public void clear() {
        if (isSelected()) {
            checkbox.uncheck();
        }
    }
}